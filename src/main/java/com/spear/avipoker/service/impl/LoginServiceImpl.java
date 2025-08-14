package com.spear.avipoker.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.domain.Authority;
import com.spear.avipoker.domain.LoginAttempt;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserActivity;
import com.spear.avipoker.domain.enumeration.LoginType;
import com.spear.avipoker.repository.LoginAttemptRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.*;
import com.spear.avipoker.security.jwt.TokenProvider;
import com.spear.avipoker.service.CasinoManagerService;
import com.spear.avipoker.service.LoginService;
import com.spear.avipoker.service.UserActivityService;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.service.util.XORCrypt;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.vm.LoginVM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class LoginServiceImpl implements LoginService {

    protected static final Logger log = LoggerFactory.getLogger(LoginServiceImpl.class);

    // treba stalo ovo da vraca, osim ako nije neka opisna greska
    private final String DEFAULT_ERROR_MESSAGE = "Unknown user";

    private final UserRepository userRepository;

    private final UserActivityService userActivityService;

    private final LoginAttemptRepository loginAttemptRepository;

    private final CasinoManagerService casinoManagerService;

    private final TokenProvider tokenProvider;

    private final AuthenticationManager authenticationManager;

    private final ApplicationProperties applicationProperties;


    private final int TIMEOUT_SECONDS_SAME_IP_DIFF_USER = 10;

    private final int TIMEOUT_SECONDS_1ST_WRONG_PASS = 10;
    private final int TIMEOUT_MINUTES_2ST_WRONG_PASS = 15;
    private final int TIMEOUT_HOURS_3RD_WRONG_PASS = 6;

    //mora da odgovara formatu koji je u igrici definisan
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("UTC"));

    public LoginServiceImpl(UserRepository userRepository, UserActivityService userActivityService, LoginAttemptRepository loginAttemptRepository, CasinoManagerService casinoManagerService, TokenProvider tokenProvider, AuthenticationManager authenticationManager, ApplicationProperties applicationProperties) {
        this.userRepository = userRepository;
        this.userActivityService = userActivityService;
        this.loginAttemptRepository = loginAttemptRepository;
        this.casinoManagerService = casinoManagerService;
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
        this.applicationProperties = applicationProperties;
    }


    // U apple modu ovo radi relaksirano, ne proverava se sve

    @Override
    public String authenticate(LoginVM loginVM, LoginType type, String ip) throws Exception {

        String username = loginVM.getUsername();
        String password = loginVM.getPassword();
        LoginAttempt loginAttempt = new LoginAttempt(loginVM.getUsername(), ip, type, loginVM.getXid(), loginVM.getDid());


        try {

            //proveri da li ima username i pass u zahtevu i da imaju minimalnu duzinu
            validateStrings(username, password, loginAttempt);

            //nadji usera u bazi ako postoji
            Optional<User> oUser = userRepository.findOneByLogin(username);

            if (oUser.isPresent()) {
                loginAttempt.setUser(oUser.get());
            }

            //proveri da li korisnik postoji u bazi
            verifyUserPresent(oUser, loginAttempt);

            //proveri broj pokusaja za username ili ip, cak ako i username ne postoji, zabelezi u bazi pokusaje!!!
            //u apple modu se ovo preskace unutar metoda, kao i ostatak dole
            verifyNumberOfAttempts(username, oUser, type, ip, loginAttempt);

            //proveri da li je potpis iz aplicije dobar (samo za tip Player, manager koristi Web sajt)
            verifyApplicationSignature(loginVM, type, loginAttempt);

            //proveri da li je user manager ili player, da ne koristi pogresnu rutu
            verifyUserType(oUser, type, loginAttempt);

            //na kraju proveri autentikaciju i generisi token
            String token = verifyUsernameAndPassword(oUser, loginVM, type, loginAttempt);

            //da i se vec logovao sa drugog uredjaja uposlednjih 6 sati, i da li je vreme slanja zahteva ok
            UserActivity userActivity = verifyUserDeviceAndTimestamp(token, loginVM, type, loginAttempt);

            //poveri da li je user aktivan, to valjda gleda ova iznad!!!

            //ako je sve ok, nema greske!!
            if (loginAttempt.isValid() && (loginAttempt.getErrors() == null || loginAttempt.getErrors().isEmpty())) {
                casinoManagerService.addCurrentLoggedUser();
                loginAttempt.setSuccess(true);
                loginAttemptRepository.save(loginAttempt);

                if (userActivity!=null) {
                    ZonedDateTime clientTime = ZonedDateTime.parse(loginVM.getDateTime(), formatter);
                    ZonedDateTime now = ZonedDateTime.now();
                    userActivity.setLastActivityServerDateTime(now);
                    userActivity.setLoginServerDateTime(now);
                    userActivity.setLastActivityClientDateTime(clientTime);
                    userActivity.setLoginClientDateTime(clientTime);
                    userActivity.setCurrentDeviceId(loginVM.getDid());

                    userActivityService.save(userActivity);
                }

                return token;

            } else {
                loginAttempt.setSuccess(false);
                loginAttemptRepository.save(loginAttempt);
                throw new BadRequestException(loginAttempt.getTopPriorityError().getClientMessage());

            }


        }
        catch (BadRequestException brew){
            //ako smo bacili nasu gresku, samo je prosledi na kontroller
            throw brew;
        }
        catch (Exception ex){
            //nepoznata greska
            log.error("Unhandled error  during login: " + ex.getMessage());
            loginAttempt.setSuccess(false);
            loginAttempt.addError(new LoginErrorUnhandledException());
            loginAttemptRepository.save(loginAttempt);

            throw new BadRequestException(loginAttempt.getTopPriorityError().getClientMessage());
        }

    }




    private void verifyUserPresent(Optional<User> oUser, LoginAttempt loginAttempt) {
        if (!oUser.isPresent()){
            log.error("Unknown user");
            loginAttempt.addError(new LoginErrorInvalidUsername());
            loginAttempt.setUsernameValid(false);
        }
        else {
            loginAttempt.setUsernameValid(true);
        }
    }


    private void validateStrings(String username, String password, LoginAttempt loginAttempt){
        if (username == null || username.length() < User.LOGIN_MIN_LENGTH || password == null || password.length() < (User.LOGIN_MIN_LENGTH-3)   ){
            log.error("Username or password too short or null: " + username);
            loginAttempt.addError(new LoginErrorInvalidStrings());
            loginAttempt.setStringsValid(false);

        }
        else {
            loginAttempt.setStringsValid(true);
        }

    }

    private void verifyNumberOfAttempts(String username, Optional<User> oUser, LoginType type, String ip, LoginAttempt loginAttempt) {

        if (applicationProperties.getAppleMode()) {
            loginAttempt.setIpDiffUserValid(true);
            return;
        }
        //prvo proveri da li je ovaj ip koriscen za neki drugi nalog u poslednjih n sati

        ZonedDateTime timeoutSameIpDiffUser = ZonedDateTime.now().minusSeconds(TIMEOUT_SECONDS_SAME_IP_DIFF_USER);
        Optional<LoginAttempt> oLoginAttemptIpDiffUSer = loginAttemptRepository.findFirstByUsernameNotAndIpAndDateTimeGreaterThanOrderByDateTimeDesc(username, ip, timeoutSameIpDiffUser);
        if (oLoginAttemptIpDiffUSer.isPresent()){
            //neko se vec logovao u poslednjih n sati sa ovog ip-a
            log.error("Attempt to login from the same ip with different user. ip: " + ip + ", username: " + username);
            String clientMessage = "You are trying to login from the same ip as another user. You need to wait " + TIMEOUT_SECONDS_SAME_IP_DIFF_USER + " seconds";
            String internalLogMessage = username + ", " + oLoginAttemptIpDiffUSer.get().getUsername();

            // String clientMessage = "In the last " + TIMEOUT_HOURS_SAME_IP_DIFF_USER + " hours, another user has tried  need to pass between ";
            loginAttempt.addError(new LoginErrorSameIpDiffUser(clientMessage, internalLogMessage));
            loginAttempt.setIpDiffUserValid(false);

            try {
                //uspavaj ga 5 sekundi
                Thread.sleep(5000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
        else {
            loginAttempt.setIpDiffUserValid(true);
        }

        //ako ne postoji user u bazi ne proveravaj ovo dole
        if (!oUser.isPresent() ){
            return;
        }

        User user = oUser.get();

        //sad proveri poslednji loginove za username
        //gledaju se samo oni gde nije bila timeout greska, npr ako je morao da ceka 15 min, ignorisi sve blokirane zahteve tokom tih 15 min

        //vrati vreme poslednjeg uspesnog logovanja
        Optional<LoginAttempt> oLastSuccess = loginAttemptRepository.findFirstByUserAndSuccessOrderByDateTimeDesc(user, true);

        ZonedDateTime period = ZonedDateTime.now().minusYears(10);
        if (oLastSuccess.isPresent()){
            //zanima na s period od poslednjeg uspesnog logovanja
            period = oLastSuccess.get().getDateTime();
        }

    //daj poslednja 3 koja nisu bila u timeoutu, A PASSWORD JE BIO POGRESAN!!!! od poslednjeg uspesnog logovanja

        List<LoginAttempt> previousUnsuccessfulAttempts = loginAttemptRepository.findByUsernameAndTimeoutValidAndPasswordValidAndDateTimeGreaterThanOrderByDateTimeDesc(username,true, false, period, PageRequest.of(0,3));

        //ako nema nijednog, sve je ok
        if (previousUnsuccessfulAttempts.size() == 0){
            loginAttempt.setTimeoutValid(true);
            return;
        }
        //ako je imao 3 neuspesna pokusaja u ovom periodu, neka ceka n sati od poslednjeg
        if (previousUnsuccessfulAttempts.size() == 3){
            LoginAttempt last = previousUnsuccessfulAttempts.get(0);
            long diffHours = Math.abs(zonedDateTimeDifference( last.getDateTime(), ZonedDateTime.now(),ChronoUnit.HOURS));
            if ( diffHours < TIMEOUT_HOURS_3RD_WRONG_PASS){
                //nije proslo dovoljno sati od poslednjeg neuspesnog pokusaja, stavi timeout gresku
                log.error("Timeout error for user: " + username +  " - 3 or more wrong attempts." );
                String clientMessage = " You need to wait " + TIMEOUT_HOURS_3RD_WRONG_PASS + " hours before next login";
                String internalLogMessage = "3 or more wrong attempts.";
                loginAttempt.addError(new LoginErrorTimeout(clientMessage, internalLogMessage));
                loginAttempt.setTimeoutValid(false);
                return;
            }
            else {
                loginAttempt.setTimeoutValid(true);
                return;
            }
        }

        //ako je imao 2 neuspesna pokusaja u ovom periodu, neka ceka n minuta od poslednjeg
        if (previousUnsuccessfulAttempts.size() == 2){
            LoginAttempt last = previousUnsuccessfulAttempts.get(0);
            long diffMinutes = Math.abs(zonedDateTimeDifference( last.getDateTime(),ZonedDateTime.now(),ChronoUnit.MINUTES));
            if (diffMinutes < TIMEOUT_MINUTES_2ST_WRONG_PASS){
                //nije proslo dovoljno sati od poslednjeg neuspesnog pokusaja, stavi timeout gresku
                log.error("Timeout error for user: " + username +  " - 2 wrong attempts." );
                String clientMessage = " You need to wait " + TIMEOUT_MINUTES_2ST_WRONG_PASS + " minutes before next login";
                String internalLogMessage = "2 wrong attempts.";
                loginAttempt.addError(new LoginErrorTimeout(clientMessage, internalLogMessage));
                loginAttempt.setTimeoutValid(false);
                return;
            }
            else {
                loginAttempt.setTimeoutValid(true);
                return;
            }
        }

        //ako je imao 1 neuspesan pokusaj u ovom periodu, neka ceka n minuta od poslednjeg
        if (previousUnsuccessfulAttempts.size() == 1){
            LoginAttempt last = previousUnsuccessfulAttempts.get(0);
            long diffSeconds = Math.abs(zonedDateTimeDifference( last.getDateTime(), ZonedDateTime.now(),ChronoUnit.SECONDS));
            if ( diffSeconds < TIMEOUT_SECONDS_1ST_WRONG_PASS){
                //nije proslo dovoljno sati od poslednjeg neuspesnog pokusaja, stavi timeout gresku
                log.error("1 wrong attempt." );
                String clientMessage = " You need to wait " + TIMEOUT_SECONDS_1ST_WRONG_PASS + " seconds before next login";
                String internalLogMessage = "Timeout error for user: " + username +  " - 1 wrong attempt.";
                loginAttempt.addError(new LoginErrorTimeout(clientMessage, internalLogMessage));
                loginAttempt.setTimeoutValid(false);
                return;
            }
            else {
                loginAttempt.setTimeoutValid(true);
                return;
            }
        }

    }

    static long zonedDateTimeDifference(ZonedDateTime d1, ZonedDateTime d2, ChronoUnit unit){
        return unit.between(d1, d2);
    }

    private void verifyApplicationSignature(LoginVM loginVM, LoginType type, LoginAttempt loginAttempt) {

        if (applicationProperties.getAppleMode()) {
            loginAttempt.setAppSignatureValid(true);
            return;
        }
        //samo za player login
        if (type!= LoginType.PLAYER){
            return;
        }

        String decrypted = "beforeDeserialization";
        try {

            //proveri validaciju
            decrypted = XORCrypt.decrypt(loginVM.getXid(), loginVM.getUsername() + "1");

            ObjectMapper mapper = new ObjectMapper();
            LoginVM result = mapper.readValue(decrypted, LoginVM.class);

            //proveri da li je potpisano lepo, ovo treba uvek da radi
            if (result.getDateTime().equals(loginVM.getDateTime()) == false ||
                    result.getDid().equals(loginVM.getDid()) == false ||
                    result.getUsername().equals(loginVM.getUsername()) == false) {

                log.error("WARNING!!! INVALID LOGIN REQUEST ERROR: " + decrypted);
                loginAttempt.addError(new LoginErrorInvalidAppSignature());
                loginAttempt.setAppSignatureValid(false);
                userActivityService.incrementXorErrorCountForCurrentUser();
                return;


            } else {
                loginAttempt.setAppSignatureValid(true);
                return;
            }
        }
        catch (Exception ex) {
            log.error("WARNING!!! Exception during checking app signature: " + ex.getMessage(),ex);
            loginAttempt.addError(new LoginErrorInvalidAppSignature());
            loginAttempt.setAppSignatureValid(false);
        }

    }

    private UserActivity verifyUserDeviceAndTimestamp(String token, LoginVM loginVM, LoginType type, LoginAttempt loginAttempt) {

        if (applicationProperties.getAppleMode()) {
            loginAttempt.setAnotherDeviceValid(true);
            return null;
        }

        //samo za player login
        if (type!= LoginType.PLAYER){
            return null;
        }

        if (token==null || token.isEmpty()){
            //ne proveravaj, nije dobar user!!!
            loginAttempt.setAnotherDeviceValid(true);
            loginAttempt.setAppSignatureValid(true);
            return null;
        }

        try {

            ZonedDateTime clientTime = ZonedDateTime.parse(loginVM.getDateTime(), formatter);
            UserActivity userActivity = userActivityService.getForCurrentUser();
            //ako je userActivity prazan, ili je deviceId prazan ili je proslo vise od 6h od poslednjeg logovanja preskoci ovo
            if (userActivity.getLastActivityServerDateTime() == null ||
                    userActivity.getCurrentDeviceId() == null ||
                    userActivity.getCurrentDeviceId().isEmpty() ||
                    DateUtil.timeDiff(ZonedDateTime.now(), userActivity.getLastActivityServerDateTime(), ChronoUnit.HOURS) > 6) {
                //sve je u redu
                loginAttempt.setAnotherDeviceValid(true);
                return  userActivity;

            } else {

                //vreme klijenta mora da bude vece od prethodnog vremena
                if (clientTime.isBefore(userActivity.getLoginClientDateTime())) {
                    log.error("WARNING!!! INVALID TIME SIGNATURE DURING LOGIN: " );
                    userActivityService.incrementXorErrorCountForCurrentUser();
                    loginAttempt.addError(new LoginErrorInvalidAppSignature());
                    loginAttempt.setAppSignatureValid(false);
                }

                if (loginVM.getDid().equals(userActivity.getCurrentDeviceId()) == false) {
                    log.error("User logged in on another device");
                    loginAttempt.addError(new LoginErrorAnotherDevice());
                    loginAttempt.setAnotherDeviceValid(false);
                    return null;
                }
                else {

                    loginAttempt.setAnotherDeviceValid(true);
                }

            }

        }
        catch (Exception ex){
            log.error("WARNING!!! Exception during checking user device and time signature: " + ex);
            loginAttempt.addError(new LoginErrorAnotherDevice());
            loginAttempt.setAnotherDeviceValid(false);
            return  null;
        }

        return  null;
    }


    private void verifyUserType( Optional<User> oUser, LoginType type, LoginAttempt loginAttempt) {
        if (oUser.isPresent()){
            User user = oUser.get();

            boolean isManager = false;
            for (Authority authority: user.getAuthorities()){
                if (authority.getName().toLowerCase().contains("manager")){
                    isManager = true;
                    break;
                }
            }

            if (type == LoginType.MANAGER && !isManager ){
                log.error("Attempt to login player via manager route");
                loginAttempt.addError(new LoginErrorInvalidType());
                loginAttempt.setTypeValid(false);
            }
            else if (type == LoginType.PLAYER && isManager ){
                log.error("Attempt to login manager via player route");
                loginAttempt.addError(new LoginErrorInvalidType());
                loginAttempt.setTypeValid(false);
            }
            else {
                loginAttempt.setTypeValid(true);
            }

        }
    }

    //kopirano iz JWT Kontrollera
    private String verifyUsernameAndPassword(Optional<User> oUser, LoginVM loginVM, LoginType type, LoginAttempt loginAttempt) {

        if (!oUser.isPresent()){
            return null;
        }

        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginVM.getUsername(), loginVM.getPassword());

            Authentication authentication = authenticationManager.authenticate(authenticationToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);

            boolean rememberMe = false;
            String jwt = tokenProvider.createToken(authentication, rememberMe);

            loginAttempt.setPasswordValid(true);

            return jwt;
        }
        catch (Exception ex){

            log.error("Login error, wrong password: " + loginVM.getPassword());
            loginAttempt.addError(new LoginErrorInvalidPassword());
            loginAttempt.setPasswordValid(false);
            return null;
        }
    }




}

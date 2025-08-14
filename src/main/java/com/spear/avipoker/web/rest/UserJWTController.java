package com.spear.avipoker.web.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spear.avipoker.domain.UserActivity;
import com.spear.avipoker.domain.enumeration.LoginType;
import com.spear.avipoker.security.jwt.JWTFilter;
import com.spear.avipoker.security.jwt.TokenProvider;
import com.spear.avipoker.service.CasinoManagerService;
import com.spear.avipoker.service.LoginService;
import com.spear.avipoker.service.UserActivityService;
import com.spear.avipoker.service.util.XORCrypt;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.util.ErrorResponseUtility;
import com.spear.avipoker.web.rest.util.JWTToken;
import com.spear.avipoker.web.rest.util.StringResponse;
import com.spear.avipoker.web.rest.vm.LoginVM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller to authenticate users.
 */
@RestController
@RequestMapping("/api")
public class UserJWTController {

    private final TokenProvider tokenProvider;

    private final Logger log = LoggerFactory.getLogger(TableGameController.class);

    private final AuthenticationManager authenticationManager;

    private final CasinoManagerService casinoManagerService;

    private final UserActivityService userActivityService;

    private final LoginService loginService;


    //mora da odgovara formatu koji je u igrici definisan
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("UTC"));;

    public UserJWTController(TokenProvider tokenProvider, AuthenticationManager authenticationManager, CasinoManagerService casinoManagerService, UserActivityService userActivityService, LoginService loginService) {
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
        this.casinoManagerService = casinoManagerService;
        this.userActivityService = userActivityService;
        this.loginService = loginService;
    }


    @PostMapping("/authenticate2")
    public ResponseEntity<JWTToken> authenticateManager(@RequestBody LoginVM loginVM, HttpServletRequest httpRequest) {

        try {
            log.debug("login request for manager: " + loginVM.getUsername() + ", ip: " + httpRequest.getRemoteAddr() + ", deviceId: " + loginVM.getDid() + ", app xid: " + loginVM.getXid() + ", app did: " + loginVM.getDid());
            String jwt = loginService.authenticate(loginVM, LoginType.MANAGER, httpRequest.getRemoteAddr() );
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);

            return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
        }
        catch (Exception ex) {
            log.error("Error in authenticate", ex);
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @PostMapping("/authenticate")
    public ResponseEntity<JWTToken> authenticatePlayer(@Valid @RequestBody LoginVM loginVM,  HttpServletRequest httpRequest) {

        try {
            log.debug("login request for player: " + loginVM.getUsername() + ", ip: " + httpRequest.getRemoteAddr() + ", deviceId: " + loginVM.getDid() + ", app xid: " + loginVM.getXid() + ", app did: " + loginVM.getDid());
            String jwt = loginService.authenticate(loginVM, LoginType.PLAYER, httpRequest.getRemoteAddr() );
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);

            return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
        }
        catch (Exception ex) {
            log.error("Error in authenticate", ex);
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

//    @PostMapping("/authenticate2")
//    public ResponseEntity<JWTToken> authorizeManager(@RequestBody LoginVM loginVM, HttpServletRequest httpRequest) {
//
//        try {
//            log.debug("manager login request from ip:" + httpRequest.getRemoteAddr() +  " for login: " + loginVM.getUsername() );
//            UsernamePasswordAuthenticationToken authenticationToken =
//                    new UsernamePasswordAuthenticationToken(loginVM.getUsername(), loginVM.getPassword());
//
//            Authentication authentication = this.authenticationManager.authenticate(authenticationToken);
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            //proveri da li je manager!!!
//
//
//            boolean rememberMe = (loginVM.isRememberMe() == null) ? false : loginVM.isRememberMe();
//            String jwt = tokenProvider.createToken(authentication, rememberMe);
//            HttpHeaders httpHeaders = new HttpHeaders();
//            httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);
//
//            return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
//        }
//        catch (Exception ex) {
//            log.error("Error in authenticate", ex);
//            if (ex.getMessage().contains("Bad credentials")){
//                ex = new BadRequestException("Unknown user");
//            }
//            return ErrorResponseUtility.createBadRequest(ex);
//        }
//    }
//
//    @PostMapping("/authenticate")
//    public ResponseEntity<JWTToken> authorize(@Valid @RequestBody LoginVM loginVM) {
//
//        try {
//            log.debug("login request: " + loginVM.getUsername() + ", deviceId: " + loginVM.getDid());
//            UsernamePasswordAuthenticationToken authenticationToken =
//                    new UsernamePasswordAuthenticationToken(loginVM.getUsername(), loginVM.getPassword());
//
//            Authentication authentication = this.authenticationManager.authenticate(authenticationToken);
//            SecurityContextHolder.getContext().setAuthentication(authentication);
//
//            //proveri da salje login iz aplikacije i da nije promenio uredjaj
//            validateLoginRequest(loginVM);
//
//            boolean rememberMe = (loginVM.isRememberMe() == null) ? false : loginVM.isRememberMe();
//            String jwt = tokenProvider.createToken(authentication, rememberMe);
//            HttpHeaders httpHeaders = new HttpHeaders();
//            httpHeaders.add(JWTFilter.AUTHORIZATION_HEADER, "Bearer " + jwt);
//
//            casinoManagerService.addCurrentLoggedUser();
//            return new ResponseEntity<>(new JWTToken(jwt), httpHeaders, HttpStatus.OK);
//        }
//        catch (Exception ex) {
//            log.error("Error in authenticate", ex);
//            if (ex.getMessage().contains("Bad credentials")){
//                ex = new BadRequestException("Unknown user");
//            }
//            return ErrorResponseUtility.createBadRequest(ex);
//        }
//    }

//    private void validateLoginRequest(LoginVM loginVM){
//
//        String decrypted = "beforeDeserialization";
//        try {
//
//            //proveri validaciju
//            decrypted = XORCrypt.decrypt(loginVM.getXid(), loginVM.getUsername() + "1");
//            System.out.println("decrypted: " + decrypted);
//
//            ObjectMapper mapper = new ObjectMapper();
//            LoginVM result = mapper.readValue(decrypted, LoginVM.class);
//
//            //proveri da li je potpisano lepo, ovo treba uvek da radi
//            if (result.getDateTime().equals(loginVM.getDateTime())==false ||
//                result.getDid().equals(loginVM.getDid())==false ||
//                result.getUsername().equals(loginVM.getUsername())==false){
//
//                log.error("WARNING!!! INVALID LOGIN REQUEST ERROR: " + decrypted);
//                userActivityService.incrementXorErrorCountForCurrentUser();
//                throw  new BadRequestException("Invalid login request");//nije ga potpisao u apliakciji
//            }
//            ZonedDateTime clientTime = ZonedDateTime.parse(loginVM.getDateTime(), formatter);
//            UserActivity userActivity = userActivityService.getForCurrentUser();
//            //ako je userActivity prazan, ili je deviceId prazan ili je proslo vise od 6h od poslednjeg logovanja preskoci ovo
//            if (userActivity.getLastActivityServerDateTime() ==null ||
//                    userActivity.getCurrentDeviceId() == null ||
//                    userActivity.getCurrentDeviceId().isEmpty() ||
//                    DateUtil.timeDiff(ZonedDateTime.now(), userActivity.getLastActivityServerDateTime(),ChronoUnit.HOURS)>6) {
//                //preskoci proveru
//            }
//            else {
//
//                //vreme klijenta moara da bude vece od prethodnog vremena
//                if (clientTime.isBefore(userActivity.getLoginClientDateTime())){
//                    log.error("WARNING!!! INVALID LOGIN REQUEST ERROR: " + decrypted);
//                    userActivityService.incrementXorErrorCountForCurrentUser();
//                    throw new BadRequestException("Invalid login request");
//                }
//
//                if (loginVM.getDid().equals(userActivity.getCurrentDeviceId())==false){
//                    throw new BadRequestException("Please logout from previous device or wait for 6h between switching devices");
//                }
//
//                //sad kada smo ovo prosli pogledaj da li se vec logovao sa ovim deviceId-om
//            }
//
//            ZonedDateTime now = ZonedDateTime.now();
//            userActivity.setLastActivityServerDateTime(now);
//            userActivity.setLoginServerDateTime(now);
//            userActivity.setLastActivityClientDateTime(clientTime);
//            userActivity.setLoginClientDateTime(clientTime);
//            userActivity.setCurrentDeviceId(loginVM.getDid());
//
//            userActivityService.save(userActivity);
//
//        } catch (BadRequestException bex)
//        {
//            throw bex;
//        } catch (Exception ex){
//            throw new BadRequestException("Invalid login request");
//        }
//
//    }

    //korisnik salje logout. Ako je sa uredjaja treba da bude potpisan lepo
    @PostMapping("/logout")
    public ResponseEntity<StringResponse> logout(@Valid @RequestBody LoginVM loginVM) {

        String decrypted = "beforeDeserialization";
        try {

            //proveri validaciju
            decrypted = XORCrypt.decrypt(loginVM.getXid(), loginVM.getUsername() + "1");

            ObjectMapper mapper = new ObjectMapper();
            LoginVM result = mapper.readValue(decrypted, LoginVM.class);

            //proveri da li je potpisano lepo, ovo treba uvek da radi
            if (result.getDateTime().equals(loginVM.getDateTime())==false ||
                    result.getDid().equals(loginVM.getDid())==false ||
                    result.getUsername().equals(loginVM.getUsername())==false){

                log.error("WARNING!!! INVALID LOGIN REQUEST ERROR: " + decrypted);
                userActivityService.incrementXorErrorCountForCurrentUser();
                throw  new BadRequestException("Invalid login request");//nije ga potpisao u apliakciji
            }

            ZonedDateTime clientTime = ZonedDateTime.parse(loginVM.getDateTime(), formatter);
            ZonedDateTime now = ZonedDateTime.now();

            UserActivity userActivity = userActivityService.getForCurrentUser();
            userActivity.setLastActivityServerDateTime(now);
            userActivity.setLastActivityClientDateTime(clientTime);
            userActivity.setCurrentDeviceId(null);  //OVO JE NAJVAZNIJE!!!!!!

            userActivityService.save(userActivity);

            return new ResponseEntity<StringResponse>(new StringResponse("ok"), null, HttpStatus.OK);

        } catch (BadRequestException bex)
        {
            throw bex;
        } catch (Exception ex){
            throw new BadRequestException("Invalid login request");
        }
    }



    /**
     * Object to return as body in JWT Authentication.
     * prebaceno u posebnu klasu
     */
//    static class JWTToken {
//
//        private String idToken;
//
//        JWTToken(String idToken) {
//            this.idToken = idToken;
//        }
//
//        @JsonProperty("id_token")
//        String getIdToken() {
//            return idToken;
//        }
//
//        void setIdToken(String idToken) {
//            this.idToken = idToken;
//        }
//    }
}

package com.spear.avipoker.service;

import com.spear.avipoker.domain.AppVersionInfo;
import com.spear.avipoker.domain.Authority;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.repository.AuthorityRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.AuthoritiesConstants;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.dto.AwardDTO;
import com.spear.avipoker.service.dto.UserSelfDTO;
import com.spear.avipoker.service.impl.DailyAwardServiceImpl;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.service.util.RandomUtil;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Created by Igor on 04/10/2020.
 */
@Service
@Transactional
public class UserService {

    private final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserBalanceService userBalanceService;

    private final AuthorityRepository authorityRepository;

    private final AppVersionInfoService appVersionInfoService;

    private final DailyAwardServiceImpl dailyAwardService;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserBalanceService userBalanceService, AuthorityRepository authorityRepository, AppVersionInfoService appVersionInfoService, DailyAwardServiceImpl dailyAwardService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userBalanceService = userBalanceService;
        this.authorityRepository = authorityRepository;
        this.appVersionInfoService = appVersionInfoService;
        this.dailyAwardService = dailyAwardService;
    }


    public UserSelfDTO getUserSelfData() throws BadRequestException {

        String login = SecurityUtils.getCurrentUserLogin();
        if (login == null || login.isEmpty()) {
           throw new BadRequestException("Unknown user");
        }
        else {
            User user = userRepository.findOneByLogin(login).orElse(null);
            AwardDTO awardDTO = null;
            if (user.getAppleUser()!=null && user.getAppleUser() == true){
                //samo za Apple usere proveri daily award
                awardDTO = dailyAwardService.checkDailyAward(user);

                //consume award ovde
                if (awardDTO !=null && awardDTO.getAmount()!=null && awardDTO.getAmount()>0){
                    int weekNr = DateUtil.getCurrentIsraeliWeekNr();
                    userBalanceService.addToUserBalance(user,weekNr, BigDecimal.valueOf(awardDTO.getAmount()),null, "Daily award for apple user" );

                }

            }

            BigDecimal balance = userBalanceService.getUserBalance(user, DateUtil.getCurrentIsraeliWeekNr());
            AppVersionInfo appVersionInfo =  appVersionInfoService.getAppVersionInfo();
            return new UserSelfDTO(user, balance, appVersionInfo, awardDTO);
        }


    }


    public String getHash(String password) {
        String encryptedPassword = passwordEncoder.encode(password);
        return encryptedPassword;
    }

    public User createUser(String login, String password, String nickname, String createdBy, Integer avatarId, Boolean isAppleUser) {



        if (login ==null || login.length()<3)
        {
            throw new BadRequestException("Login has to be at least 3 characters long");
        }

        if (nickname ==null || nickname.length()< 3)
        {
            throw new BadRequestException("Nickname has to be at least 3 characters long");
        }


        if (password ==null || password.length()<6)
        {
            throw new BadRequestException("Password has to be at least 6 characters long");
        }

        Optional<User> oExistingUser = userRepository.findOneByLogin(login);
        if (oExistingUser.isPresent())
        {
            throw new BadRequestException("User with this login already exists. Choose different login");
        }

        oExistingUser = userRepository.findOneByNickname(nickname);
        if (oExistingUser.isPresent())
        {
            throw new BadRequestException("User with this nickname already exists. Choose different nickname");
        }

        User newUser = new User();
        Optional<Authority> oAuthority = authorityRepository.findById(AuthoritiesConstants.USER);
        Authority authority = oAuthority.get();

        Set<Authority> authorities = new HashSet<>();
        String encryptedPassword = passwordEncoder.encode(password);
        newUser.setLogin(login);

        // new user gets initially a generated password
        newUser.setPassword(encryptedPassword);
        newUser.setNickname(nickname);
        newUser.setAvatarId(avatarId);
        newUser.setAppleUser(isAppleUser);

        //hard code!!!!
        newUser.setCountry("IL");

        // new user is not active
        newUser.setActivated(true);

        // new user gets registration key
        newUser.setActivationKey(RandomUtil.generateActivationKey());
        authorities.add(authority);
        newUser.setAuthorities(authorities);
        newUser.setCreatedBy(createdBy);
        userRepository.save(newUser);
        log.debug("Created Information for User: {}", newUser);
        return newUser;
    }



    public User setUserStatus(int userId, boolean enabled) throws BadRequestException{
        Optional<User> oUser = userRepository.findById((long)userId);
        if (!oUser.isPresent())
        {
            throw new BadRequestException("Unknown user");
        }

        User user = oUser.get();
        user.setActivated(enabled);

        userRepository.save(user);
        return user;
    }

    public User changeUserPasswordUnconditional(int userId, String newPassword) throws BadRequestException{
        Optional<User> oUser = userRepository.findById((long)userId);
        if (!oUser.isPresent())
        {
            throw new BadRequestException("Unknown user");
        }

        if (newPassword==null || newPassword.length()< User.PASSWORD_MIN_LENGTH){
            throw new BadRequestException("Min password length is " + User.PASSWORD_MIN_LENGTH);
        }

        User user = oUser.get();
        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
        return user;
    }



}

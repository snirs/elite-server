package com.spear.avipoker.service.impl;

import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserBalanceHistory;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.domain.manager.UserManager;
import com.spear.avipoker.repository.UserBalanceHistoryRepository;
import com.spear.avipoker.repository.UserWeekRepository;
import com.spear.avipoker.repository.manager.UserManagerRepository;
import com.spear.avipoker.service.UserWeekService;
import com.spear.avipoker.service.manager.ManagerWeekService;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.errors.InternalServerErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 * manager week service je zaduzen za user week service!!!! niko drugi ne bi trebalo da poziva user week service
 */
@Service

public class UserWeekServiceImpl implements UserWeekService {

    Map<Integer, Object> locks = new HashMap<>();

    @Autowired
    UserWeekRepository userWeekRepository;

    @Autowired
    UserManagerRepository userManagerRepository;

    @Autowired
    UserBalanceHistoryRepository userBalanceHistoryRepository;

    //oManagerWeek se prosledjuje kada pocinje nedelja i dodeljuju se useri
    //u principu to bi trebalo da se desi uvek pre nego sto se iz neke igre pozove ova metoda.
    //ostavili smo za svaki slucaj
    @Override
    public Optional<UserWeek> getUserWeek(User user, int weekNr) {

        Optional<UserWeek> oUserWeek = userWeekRepository.findOneByUserAndWeekNr(user, weekNr);
        return oUserWeek;
    }


    @Override
    public UserWeek save(UserWeek userWeek) {

        //VRLO VAZNO FLUSH
        return userWeekRepository.saveAndFlush(userWeek);
    }

    //ovo treba da kreira samo ManagerWeekService. Sumu managera se umanjuje  u pozivu ove metode
    @Override
    public UserWeek createUserWeek(User user, Integer weekNr, Integer availableManagerSum) throws InternalServerErrorException
    {
        Optional<UserWeek> oUserWeek = getUserWeek(user, weekNr);
        if (oUserWeek.isPresent()){
            throw new InternalServerErrorException("User week already exists");
        }

        UserManager userManager = userManagerRepository.findOneByUser(user);



        UserWeek userWeek = new UserWeek();
        userWeek.setUser(user);
        userWeek.setManager(userManager.getManager());
        userWeek.setWeekNr(weekNr);

        //ako manageru nije ostalo para, useru ide manje
        Integer userStartBalance = 0;

        if (user.getAppleUser()!=null && user.getAppleUser() == true){
            //za apple, prenesi iz prosle nedelje. ako nema nista za proslu nedelju postavi na nulu
            Optional<UserWeek> oPrevWeek = userWeekRepository.findOneByUserAndWeekNr(user, weekNr-1);
            if (oPrevWeek.isPresent()){
                //gube se decimale ali koga je briga
                userStartBalance = oPrevWeek.get().getBalance().intValue();
            }

        }
        else {
            //normalan slucaj dodeli mu koliko je manager rekao
            userStartBalance = Math.min(availableManagerSum, userManager.getWeeklyStart());

        }


        userWeek.setStartBalance( userStartBalance);
        userWeek.setBalance(BigDecimal.valueOf(userStartBalance));
        userWeek.setAddedBalance(0);

        UserWeek fromDb = userWeekRepository.save(userWeek);

        BigDecimal endAmount = BigDecimal.valueOf(userStartBalance);
        UserBalanceHistory userBalanceHistory = new UserBalanceHistory(user,weekNr,BigDecimal.ZERO, endAmount, endAmount,null,false,"Create user week" );
        userBalanceHistoryRepository.save(userBalanceHistory);
        return fromDb;

    }

}

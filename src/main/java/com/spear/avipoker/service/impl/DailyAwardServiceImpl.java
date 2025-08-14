package com.spear.avipoker.service.impl;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.service.UserService;
import com.spear.avipoker.service.UserWeekService;
import com.spear.avipoker.service.dto.AwardDTO;
import com.spear.avipoker.service.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Random;

@Service
public class DailyAwardServiceImpl {

    @Autowired
    UserRepository userRepository;


    @Autowired
    UserWeekService userWeekService;

    public AwardDTO checkDailyAward(User user) {

        //ako nije Apple user ne vracaj nista
        if (user.getAppleUser()==null ||  user.getAppleUser() == false){
            return  null;
        }

        Optional<UserWeek> oUserWeeek = userWeekService.getUserWeek(user, DateUtil.getCurrentIsraeliWeekNr());
        if (oUserWeeek.isPresent() == false){
            return  null;
        }
        if (oUserWeeek.get().getBalance().compareTo(BigDecimal.valueOf(1000))>=0){
            //ima dovoljno para
            return null;
        }

        if (user.getLastDailyAward() == null)
        {
            //prvi put se loguje,daj mu nagradu
            user.setLastDailyAward(ZonedDateTime.now());

            userRepository.save(user);
            return getDailyAward(user);
        }
        else
        {
            float hourDiff = zonedDateTimeDifference( user.getLastDailyAward(), ZonedDateTime.now(), ChronoUnit.HOURS);

            if (hourDiff < 18)
            {
                //nije jos vreme za nagradu, izadji
                return null;
            }
            else
            {

                user.setLastDailyAward(ZonedDateTime.now());

                userRepository.save(user);
                return getDailyAward(user);
            }

        }

    }

    static long zonedDateTimeDifference(ZonedDateTime d1, ZonedDateTime d2, ChronoUnit unit){
        return unit.between(d1, d2);
    }

    private AwardDTO getDailyAward(User user )  {
        AwardDTO award = new AwardDTO();
        award.setType("Daily Award");
        award.setAmount(100);
        return award;
    }

}

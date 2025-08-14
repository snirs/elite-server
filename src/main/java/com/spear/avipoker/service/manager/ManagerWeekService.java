package com.spear.avipoker.service.manager;

import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.web.rest.errors.BadRequestException;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Created by Igor on 16/12/2020.
 */
public interface ManagerWeekService {


    //manager week service je zaduzen za user week service!!!! niko drugi ne bi trebalo da poziva user week service
    // Optional<UserWeek> getUserWeek(User user, int weekNr);

    //  Optional<ManagerWeek> getManagerWeek(User manager, int weekNr);

    // ManagerWeek save(ManagerWeek managerWeek);

    Optional<ManagerWeek> getManagerWeek(User manager, int weekNr, boolean forceCreate);

    //Optional<ManagerWeek> getManagerWeek(User manager, int weekNr);

    Optional<UserWeek> getUserWeek(User user, int weekNr);

    BigDecimal updateUserWeekBalance(User user, Integer weekNr, BigDecimal changeAmount, boolean managerTransfer, Long userTableSessionId, String message) throws BadRequestException;

    ManagerWeek adminAddToManagerWeek(User manager, Integer weekNr, Integer amount) throws BadRequestException;

    ManagerWeek adminSubtractFromManagerWeek(User manager, Integer weekNr, Integer amount) throws BadRequestException;
}

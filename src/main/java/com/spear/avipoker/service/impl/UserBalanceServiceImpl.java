package com.spear.avipoker.service.impl;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.repository.manager.UserManagerRepository;
import com.spear.avipoker.service.UserBalanceService;
import com.spear.avipoker.service.manager.ManagerWeekService;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Created by Igor on 28/11/2020.
 */
@Service
public class UserBalanceServiceImpl implements UserBalanceService {


    @Autowired
    public UserManagerRepository userManagerRepository;

    private final ManagerWeekService managerWeekService;

    public UserBalanceServiceImpl(ManagerWeekService managerWeekService) {
        this.managerWeekService = managerWeekService;
    }

    @Override
    public BigDecimal getUserBalance(User user,  Integer weekNr) {
        return updateUserBalance(user,  weekNr, BigDecimal.ZERO, false, null, null);
    }

    @Override
    public BigDecimal subtractFromUserBalance(User user, Integer weekNr, BigDecimal amount, Long userTableSessionId, String message) {
        return updateUserBalance(user, weekNr, amount.multiply(BigDecimal.valueOf(-1l)) , false, userTableSessionId, message);
    }

    @Override
    public BigDecimal addToUserBalance(User user, Integer weekNr, BigDecimal amount, Long userTableSessionId, String message) {
        return updateUserBalance(user, weekNr, amount, false, userTableSessionId, message);
    }

    @Override
    public BigDecimal managerTransfer(User user, Integer weekNr, BigDecimal amount) {
        return updateUserBalance(user, weekNr, amount, true, null, "Manager transfer");
    }

    //managerWeekService je zaduzen za user balance
    private BigDecimal updateUserBalance(User user, Integer weekNr, BigDecimal changeAmount, boolean managerTransfer, Long userTableSessionId, String message) throws BadRequestException {
        return managerWeekService.updateUserWeekBalance(user,weekNr, changeAmount, managerTransfer, userTableSessionId, message);

    }

}

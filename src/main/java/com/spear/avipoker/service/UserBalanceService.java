package com.spear.avipoker.service;

import com.spear.avipoker.domain.User;

import java.math.BigDecimal;

/**
 * Created by Igor on 28/11/2020.
 */
public interface UserBalanceService {

     BigDecimal getUserBalance(User user, Integer weekNr);

     BigDecimal subtractFromUserBalance(User user, Integer weekNr, BigDecimal amount, Long userTableSessionId, String message); //ovo su promene kada user igra igru

     BigDecimal addToUserBalance(User user, Integer weekNr, BigDecimal amount, Long userTableSessionId, String message);//ovo su promene kada user igra igru

     BigDecimal managerTransfer(User user, Integer weekNr, BigDecimal amount);

}

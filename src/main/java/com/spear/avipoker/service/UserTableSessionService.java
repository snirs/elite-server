package com.spear.avipoker.service;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserTableSession;
import com.spear.avipoker.service.dto.BuyInValuesDTO;
import com.spear.avipoker.web.rest.errors.BadRequestException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by Igor on 28/11/2020.
 */
public interface UserTableSessionService {

    UserTableSession closeActiveSession(UserTableSession userTableSession, String message) throws BadRequestException;

    UserTableSession startNewUserTableSession(User user, CasinoTable casinoTable, BigDecimal buyInAmount, String message);

    BuyInValuesDTO getMinBuyInValueForReturningUser(String tableUuid) throws BadRequestException;

    BigDecimal getMinBuyInValueForReturningUser(User user, CasinoTable casinoTable) throws BadRequestException;

    void saveAll(List<UserTableSession> sessionList);

    //void addChipsToTable(User user, CasinoTable casinoTable, int amount);

    void addChipsToTable(  UserTableSession session, BigDecimal amount);

    UserTableSession switchToNewWeekSession(UserTableSession userTableSession) throws BadRequestException;
}

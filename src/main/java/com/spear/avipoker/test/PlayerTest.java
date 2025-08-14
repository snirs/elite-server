package com.spear.avipoker.test;

import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.web.rest.errors.BadRequestException;

import java.math.BigDecimal;

public class PlayerTest {


    public String nickname;
    public BigDecimal roundBetAmount;
    public BigDecimal actionAmount;
    public BigDecimal sessionBalance;
    public PlayerGameActionType action;
    public BigDecimal betAmount;


    public PlayerTest(String nickname, BigDecimal sessionBalance) {
        this.nickname = nickname;
        this.sessionBalance = sessionBalance;
        this.roundBetAmount = BigDecimal.ZERO;
        this.betAmount  = BigDecimal.ZERO;
    }

    public BigDecimal getActionAmount() {
        return actionAmount;
    }

    public void setActionAmount(BigDecimal actionAmount) {
        this.actionAmount = actionAmount;
    }

    public BigDecimal getSessionBalance() {
        return sessionBalance;
    }

    public void setSessionBalance(BigDecimal sessionBalance) {
        this.sessionBalance = sessionBalance;
    }

    public BigDecimal getBetAmount() {
        return betAmount;
    }

    public void setBetAmount(BigDecimal betAmount) {
        this.betAmount = betAmount;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public BigDecimal getRoundBetAmount() {
        return roundBetAmount;
    }

    public void setRoundBetAmount(BigDecimal roundBetAmount) {
        this.roundBetAmount = roundBetAmount;
    }


    public PlayerGameActionType getAction() {
        return action;
    }

    public void setAction(PlayerGameActionType action) {
        this.action = action;
    }

    public void addBetAmount(BigDecimal betAmount) {
        if(this.betAmount==null){
            this.betAmount = BigDecimal.ZERO;
        }
        this.betAmount = this.betAmount.add(betAmount);

    }


    public void addAmount(BigDecimal amount) {
        sessionBalance = sessionBalance.add(amount);
        if (sessionBalance.compareTo(BigDecimal.ZERO) <0) throw new BadRequestException("Session balance less than zero");
    }
}

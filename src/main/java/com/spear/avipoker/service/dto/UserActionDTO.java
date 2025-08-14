package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.enumeration.PlayerGameActionType;

import java.math.BigDecimal;

public class UserActionDTO extends DefaultUserRequestDTO {


    private BigDecimal betAmount;

    private PlayerGameActionType currentRoundAction;

    public BigDecimal getBetAmount() {
        return betAmount;
    }

    public void setBetAmount(BigDecimal betAmount) {
        this.betAmount = betAmount;
    }


    public PlayerGameActionType getCurrentRoundAction() {
        return currentRoundAction;
    }

    public void setCurrentRoundAction(PlayerGameActionType currentRoundAction) {
        this.currentRoundAction = currentRoundAction;
    }
}

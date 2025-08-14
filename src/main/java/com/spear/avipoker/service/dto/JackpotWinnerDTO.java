package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.game.data.PlayerData;

import java.math.BigDecimal;

public class JackpotWinnerDTO {

    private String winnerUuid;

    private BigDecimal jackpotAmount;

    public JackpotWinnerDTO(PlayerData winner, BigDecimal amount){
        this.winnerUuid = winner.getUser().getUuid().toString();
        this.jackpotAmount = amount;
    }

    public String getWinnerUuid() {
        return winnerUuid;
    }

    public void setWinnerUuid(String winnerUuid) {
        this.winnerUuid = winnerUuid;
    }

    public BigDecimal getJackpotAmount() {
        return jackpotAmount;
    }

    public void setJackpotAmount(BigDecimal jackpotAmount) {
        this.jackpotAmount = jackpotAmount;
    }
}

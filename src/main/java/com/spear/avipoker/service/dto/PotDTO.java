package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.game.data.PotData;

import java.math.BigDecimal;

public class PotDTO {
    private int index;
    private BigDecimal houseCommission;
    private BigDecimal jackpotCommission;
    private BigDecimal value;
    private BigDecimal commission;
    private BigDecimal roundValue;

    public PotDTO(){

    }

    public PotDTO(PotData potData , int index){
        this.index = index;
        this.value = potData.getValue();
        this.houseCommission = potData.getHouseCommission();
        this.commission = potData.getCommission();
        this.roundValue = potData.getRoundValue();
        this.jackpotCommission =  potData.getJackpotCommission();
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public BigDecimal getHouseCommission() {
        return houseCommission;
    }

    public void setHouseCommission(BigDecimal houseCommission) {
        this.houseCommission = houseCommission;
    }

    public BigDecimal getJackpotCommission() {
        return jackpotCommission;
    }

    public void setJackpotCommission(BigDecimal jackpotCommission) {
        this.jackpotCommission = jackpotCommission;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public void setCommission(BigDecimal commission) {
        this.commission = commission;
    }

    public BigDecimal getRoundValue() {
        return roundValue;
    }

    public void setRoundValue(BigDecimal roundValue) {
        this.roundValue = roundValue;
    }
}

package com.spear.avipoker.test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PotTest {

    public static final BigDecimal TOTAL_COMMISSION_RATE = new BigDecimal("0.05");
    public static final BigDecimal HOUSE_COMMISSION_RATE = new BigDecimal("0.04");
    public static final BigDecimal JACKPOT_COMMISSION_RATE = new BigDecimal("0.01");

    public List<String> playersNicknames;
    private BigDecimal value;
    private BigDecimal currentBet;
    private BigDecimal commission;
    private BigDecimal amountForCommission;
    private BigDecimal roundValue;
    private BigDecimal houseCommission;
    private BigDecimal jackpotCommission;

    public PotTest(){
        this.playersNicknames = new ArrayList<>();
        this.value = BigDecimal.ZERO;
        this.currentBet = BigDecimal.ZERO;
        this.commission = BigDecimal.ZERO;
        this.amountForCommission = BigDecimal.ZERO;
        this.roundValue = BigDecimal.ZERO;
        this.jackpotCommission = BigDecimal.ZERO;
        this.houseCommission = BigDecimal.ZERO;
    }

    public PotTest(List<String> playersNicknames, BigDecimal value, BigDecimal currentBet){
        this.playersNicknames = playersNicknames;
        this.value = value;
        this.currentBet = currentBet;
        this.commission = BigDecimal.ZERO;
        this.amountForCommission = currentBet;
    }



    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
        this.value = this.value.setScale(2, BigDecimal.ROUND_HALF_EVEN);
        this.amountForCommission = value;
        this.amountForCommission = this.amountForCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
    }

    public void addValue(BigDecimal value) {
        this.value= this.value.add(value);
        this.value = this.value.setScale(2, BigDecimal.ROUND_HALF_EVEN);
        this.amountForCommission = this.value;
        this.amountForCommission = this.amountForCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
    }

    public BigDecimal getCurrentBet() {
        return currentBet;
    }

    public void setCurrentBet(BigDecimal currentBet) {
        this.currentBet = currentBet;
        //this.currentBet = this.currentBet.setScale(2, BigDecimal.ROUND_HALF_EVEN);
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public void setCommission(BigDecimal commission, boolean isJackpotFull) {
        this.commission = commission;
        this.commission = this.commission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
        this.jackpotCommission = JACKPOT_COMMISSION_RATE.divide(TOTAL_COMMISSION_RATE,2, RoundingMode.HALF_UP).multiply(this.commission);
        this.jackpotCommission = this.jackpotCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
        this.houseCommission =  HOUSE_COMMISSION_RATE.divide(TOTAL_COMMISSION_RATE,2, RoundingMode.HALF_UP).multiply(this.commission);
        this.houseCommission = this.houseCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
    }

    public BigDecimal getAmountForCommission() {
        return amountForCommission;
    }

    public void setAmountForCommission(BigDecimal amountForCommission) {
        this.amountForCommission = amountForCommission;
        this.amountForCommission = this.amountForCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
    }

    public BigDecimal getRoundValue() {
        return roundValue;
    }

    public void setRoundValue(BigDecimal roundValue) {
        this.roundValue = roundValue;
    }

    public void calculateCommission(boolean isJackpotFull){
        this.commission = value.multiply(TOTAL_COMMISSION_RATE);
        this.commission = this.commission.setScale(2, BigDecimal.ROUND_HALF_EVEN);

        if (isJackpotFull == false) {
            this.jackpotCommission =  this.value.multiply(JACKPOT_COMMISSION_RATE);
            this.houseCommission =  this.value.multiply(HOUSE_COMMISSION_RATE);
        }
        else {
            this.jackpotCommission = BigDecimal.ZERO;
            this.houseCommission =  this.value.multiply(HOUSE_COMMISSION_RATE.add(JACKPOT_COMMISSION_RATE));
        }
        this.jackpotCommission = this.jackpotCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
        this.houseCommission = this.houseCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
//        if(!isJackpotFull){
//            this.jackpotCommission =  this.value.multiply(JACKPOT_COMMISSION_RATE);
//        }
//
//        this.houseCommission =  this.value.multiply(HOUSE_COMMISSION_RATE);
    }

    public BigDecimal getJackpotCommission() {
        return jackpotCommission;
    }

    public BigDecimal getHouseCommission() {
        return houseCommission;
    }
}

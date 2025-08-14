package com.spear.avipoker.domain.game.data;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.TableGameStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PotData {

    public static final BigDecimal TOTAL_COMMISSION_RATE = new BigDecimal("0.05");
    public static final BigDecimal HOUSE_COMMISSION_RATE = new BigDecimal("0.04");
    public static final BigDecimal JACKPOT_COMMISSION_RATE = new BigDecimal("0.01");

    private List<UUID> playersUuid;
    private BigDecimal value;
    private BigDecimal currentBet;
    private BigDecimal commission;
    private BigDecimal amountForCommission;
    private BigDecimal roundValue;
    private BigDecimal houseCommission;
    private BigDecimal jackpotCommission;

    public PotData(){
        this.playersUuid = new ArrayList<>();
        this.value = BigDecimal.ZERO;
        this.currentBet = BigDecimal.ZERO;
        this.commission = BigDecimal.ZERO;
        this.amountForCommission = BigDecimal.ZERO;
        this.roundValue = BigDecimal.ZERO;
        this.jackpotCommission = BigDecimal.ZERO;
        this.houseCommission = BigDecimal.ZERO;
    }

    public PotData(List<UUID> playersUuid, BigDecimal value, BigDecimal currentBet){
        this.playersUuid = playersUuid;
        this.value = value;
        this.currentBet = currentBet;
        this.commission = BigDecimal.ZERO;
        this.amountForCommission = currentBet;
    }

    public List<UUID> getPlayersUuid() {
        return playersUuid;
    }

    public void setPlayersUuid(List<UUID> playersUuid) {
        this.playersUuid = playersUuid;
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

//    public void setCommission(BigDecimal commission, boolean isJackpotFull) {
//        this.commission = commission;
//        this.commission = this.commission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
//        this.jackpotCommission = JACKPOT_COMMISSION_RATE.divide(TOTAL_COMMISSION_RATE,2, RoundingMode.HALF_UP).multiply(this.commission);
//        this.jackpotCommission = this.jackpotCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
//        this.houseCommission =  HOUSE_COMMISSION_RATE.divide(TOTAL_COMMISSION_RATE,2, RoundingMode.HALF_UP).multiply(this.commission);
//        this.houseCommission = this.houseCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN);
//    }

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

    public void calculateCommission(boolean isJackpotFull, Boolean flopPerformed, Boolean cardsShown){

        if (!flopPerformed && !cardsShown){//nikada nismo doslu u flop, i nismo otvorili karte nema commission
            System.out.println("Calculate commisssion, nema provizije u preflopu");
            this.amountForCommission = BigDecimal.ZERO;
            this.commission = BigDecimal.ZERO;
            this.jackpotCommission = BigDecimal.ZERO;
            this.houseCommission = BigDecimal.ZERO;
        }
        else {
            //ispada da je amountForCommission nepotreban, videcemo u testiranju
            this.amountForCommission = this.value;
            System.out.println("Calculate commisssion, amount for commision: " + amountForCommission);

            this.commission = amountForCommission.multiply(TOTAL_COMMISSION_RATE);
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
        }
    }

    public BigDecimal getJackpotCommission() {
        return jackpotCommission;
    }

    public BigDecimal getHouseCommission() {
        return houseCommission;
    }
}

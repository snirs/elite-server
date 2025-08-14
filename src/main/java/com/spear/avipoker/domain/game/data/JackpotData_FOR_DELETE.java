package com.spear.avipoker.domain.game.data;

import com.spear.avipoker.service.util.HashUtil;

import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;


public class JackpotData_FOR_DELETE {

    public static final long PLAYER_TIME_FOR_JACKPOT =  20000;// 600000;
    private Integer minValue;
    private Integer maxValue;
    private BigDecimal currentValue;
    private BigDecimal nextJackpot;

//    public JackpotData(){
//
//    }
//
//    public JackpotData(int minValue, int maxValue){
//        this.minValue = minValue;
//        this.maxValue = maxValue;
//        this.currentValue = BigDecimal.ZERO;
//
//        this.nextJackpot = getRandomValue();
//
//        System.out.println("NEXT JACPOT: " + this.nextJackpot);
//    }

    public BigDecimal getRandomValue()
    {
       return BigDecimal.valueOf(this.minValue  + (int) (Math.random()*(this.maxValue-this.minValue)));
    }

    public Integer getMinValue() {
        return minValue;
    }

    public void setMinValue(Integer minValue) {
        this.minValue = minValue;
    }

    public Integer getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(Integer maxValue) {
        this.maxValue = maxValue;
    }

    public BigDecimal getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(BigDecimal currentValue) {
        this.currentValue = currentValue;
    }

    public BigDecimal getNextJackpot() {
        return nextJackpot;
    }

    public void setNextJackpot(BigDecimal nextJackpot) {
        this.nextJackpot = nextJackpot;
    }

    public void addToValue(BigDecimal value){
        this.currentValue = currentValue.add(value);
        if(this.currentValue.compareTo(BigDecimal.valueOf(this.maxValue)) > 0){
            this.currentValue = BigDecimal.valueOf(this.maxValue);
        }
    }


    //pomereno u GameServiceImpl checkForJackpot

    public boolean checkJackpotForTableUuid(String uuid)throws InvalidKeyException, NoSuchAlgorithmException {
//        byte[] bytes = HashUtil.generateHMAC_SHA256("JAckPot_winner", uuid);
//        int[] numbers = HashUtil.bytes_to_numbers((int)this.maxValue, bytes);
//        return numbers[0]<=this.currentValue;

        return this.nextJackpot.compareTo(this.currentValue) <= 0;

    }


    //pomereno u GameServiceImpl resetJackpot
    public void resetJackpot(){
        this.currentValue = BigDecimal.ZERO;

        this.nextJackpot =  getRandomValue();
    }
}

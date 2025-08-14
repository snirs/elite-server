package com.spear.avipoker.service.dto;

import java.math.BigDecimal;

/**
 * Created by Igor on 13/12/2020.
 * min max za ulaz na sto, za usera koji je poslao zahtev
 * user balance utice na max. ne moze vise od onoga sto ima u balansu
 */
public class BuyInValuesDTO {

    private BigDecimal tableMinBuyIn;
    private BigDecimal tableMaxBuyIn;
    private BigDecimal userBalance;
    private BigDecimal amountForReturn;

    public BigDecimal getTableMinBuyIn() {
        return tableMinBuyIn;
    }

    public void setTableMinBuyIn(BigDecimal tableMinBuyIn) {
        this.tableMinBuyIn = tableMinBuyIn;
    }

    public BigDecimal getTableMaxBuyIn() {
        return tableMaxBuyIn;
    }

    public void setTableMaxBuyIn(BigDecimal tableMaxBuyIn) {
        this.tableMaxBuyIn = tableMaxBuyIn;
    }

    public BigDecimal getUserBalance() {
        return userBalance;
    }

    public void setUserBalance(BigDecimal userBalance) {
        this.userBalance = userBalance;
    }

    public BigDecimal getAmountForReturn() {
        return amountForReturn;
    }

    public void setAmountForReturn(BigDecimal amountForReturn) {
        this.amountForReturn = amountForReturn;
    }
}

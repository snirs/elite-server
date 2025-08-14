package com.spear.avipoker.service.manager.dto;

import java.math.BigDecimal;

/**
 * Created by Igor on 25/11/2020.
 */
public class ManagerDetailedWeekReportUserItemDTO {

    private int userId;
    private String nickname;
    private Integer weeklyStart;//ovo je iz podesavanja koliko ce mu biti dodeljeno
    private BigDecimal startBalance;//ovo je vrednost weekly starta koja je vazila na pocetak te nedelje, najcesce ista ali moze da bude i razlicita
    private BigDecimal addedBalance;
    private BigDecimal balance;
    private BigDecimal profit;
    private boolean enabled;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public BigDecimal getStartBalance() {
        return startBalance;
    }

    public void setStartBalance(BigDecimal startBalance) {
        this.startBalance = startBalance;
    }

    public BigDecimal getAddedBalance() {
        return addedBalance;
    }

    public void setAddedBalance(BigDecimal addedBalance) {
        this.addedBalance = addedBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public void setProfit(BigDecimal profit) {
        this.profit = profit;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getWeeklyStart() {
        return weeklyStart;
    }

    public void setWeeklyStart(Integer weeklyStart) {
        this.weeklyStart = weeklyStart;
    }
}

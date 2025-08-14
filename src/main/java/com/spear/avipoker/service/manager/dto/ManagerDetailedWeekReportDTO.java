package com.spear.avipoker.service.manager.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created by Igor on 25/11/2020.
 */
public class ManagerDetailedWeekReportDTO {

    private Integer weekNr;

    private BigDecimal sumStartBalance;
    private BigDecimal sumAddedBalance;
    private BigDecimal sumBalance;
    private BigDecimal sumProfit;

    private List<ManagerDetailedWeekReportUserItemDTO> users;

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public List<ManagerDetailedWeekReportUserItemDTO> getUsers() {
        return users;
    }

    public void setUsers(List<ManagerDetailedWeekReportUserItemDTO> users) {
        this.users = users;
    }

    public BigDecimal getSumStartBalance() {
        return sumStartBalance;
    }

    public void setSumStartBalance(BigDecimal sumStartBalance) {
        this.sumStartBalance = sumStartBalance;
    }

    public BigDecimal getSumAddedBalance() {
        return sumAddedBalance;
    }

    public void setSumAddedBalance(BigDecimal sumAddedBalance) {
        this.sumAddedBalance = sumAddedBalance;
    }

    public BigDecimal getSumBalance() {
        return sumBalance;
    }

    public void setSumBalance(BigDecimal sumBalance) {
        this.sumBalance = sumBalance;
    }

    public BigDecimal getSumProfit() {
        return sumProfit;
    }

    public void setSumProfit(BigDecimal sumProfit) {
        this.sumProfit = sumProfit;
    }
}

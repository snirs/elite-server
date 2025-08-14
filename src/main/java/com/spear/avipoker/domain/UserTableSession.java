package com.spear.avipoker.domain;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

/**
 * Created by Igor on 28/11/2020.
 */
@Entity
public class UserTableSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private CasinoTable casinoTable;

    @Column
    private ZonedDateTime startTime;

    @Column
    private ZonedDateTime endTime;

    @Column
    private BigDecimal userStartBalance;

    @Column
    private Integer weekNr;

    @Column
    private BigDecimal addedBalance; //chipobi koji su dodati na sto

    @Column
    private BigDecimal startBalance;

    @Column
    private BigDecimal currentBalance;

    @Column
    private BigDecimal endBalance;


    public BigDecimal getUserStartBalance() {
        return userStartBalance;
    }

    public void setUserStartBalance(BigDecimal userStartBalance) {
        this.userStartBalance = userStartBalance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public CasinoTable getCasinoTable() {
        return casinoTable;
    }

    public void setCasinoTable(CasinoTable casinoTable) {
        this.casinoTable = casinoTable;
    }

    public ZonedDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(ZonedDateTime startTime) {
        this.startTime = startTime;
    }

    public ZonedDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(ZonedDateTime endTime) {
        this.endTime = endTime;
    }

    public BigDecimal getStartBalance() {
        return startBalance;
    }

    public void setStartBalance(BigDecimal startBalance) {
        this.startBalance = startBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public BigDecimal getEndBalance() {
        return endBalance;
    }

    public void setEndBalance(BigDecimal endBalance) {
        this.endBalance = endBalance;
    }

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public BigDecimal getAddedBalance() {
        if (addedBalance==null)
            addedBalance = BigDecimal.ZERO;
        return addedBalance;
    }

    public void setAddedBalance(BigDecimal addedBalance) {
        this.addedBalance = addedBalance;
    }
}

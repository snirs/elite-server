package com.spear.avipoker.domain;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Entity
public class UserBalanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @Column
    private ZonedDateTime dateTime;

    @Column
    private Integer weekNr;

    @Column
    private BigDecimal startAmount;

    @Column
    private BigDecimal changeAmount;

    @Column
    private BigDecimal endAmount;

    @Column
    private Long userTableSessionId;

    @Column
    private String message;

    @Column
    private Boolean managerTransfer;

    public UserBalanceHistory(User user, Integer weekNr, BigDecimal startAmount, BigDecimal changeAmount, BigDecimal endAmount, Long userTableSessionId, Boolean managerTransfer, String message) {
        this.user = user;
        this.dateTime = ZonedDateTime.now();
        this.weekNr = weekNr;
        this.startAmount = startAmount;
        this.changeAmount = changeAmount;
        this.endAmount = endAmount;
        this.userTableSessionId = userTableSessionId;
        this.managerTransfer = managerTransfer;
        this.message = message;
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

    public ZonedDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(ZonedDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public BigDecimal getStartAmount() {
        return startAmount;
    }

    public void setStartAmount(BigDecimal startAmount) {
        this.startAmount = startAmount;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public void setChangeAmount(BigDecimal changeAmount) {
        this.changeAmount = changeAmount;
    }

    public BigDecimal getEndAmount() {
        return endAmount;
    }

    public void setEndAmount(BigDecimal endAmount) {
        this.endAmount = endAmount;
    }

    public Long getUserTableSessionId() {
        return userTableSessionId;
    }

    public void setUserTableSessionId(Long userTableSessionId) {
        this.userTableSessionId = userTableSessionId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

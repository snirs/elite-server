package com.spear.avipoker.domain;

import org.hibernate.annotations.ColumnTransformer;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Created by Igor on 04/12/2020.
 */
@Entity
public class UserWeek {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private User manager;

    @Column
    private Integer weekNr;

    @Column
    private Integer startBalance;

    @Column
    private Integer addedBalance; //ovo je balance koji mu je manager dodao

    @Column
    private BigDecimal balance; //balance se menja kako igra novac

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

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public Integer getStartBalance() {
        return startBalance;
    }

    public void setStartBalance(Integer startBalance) {
        this.startBalance = startBalance;
    }

    public Integer getAddedBalance() {
        return addedBalance;
    }

    public void setAddedBalance(Integer addedBalance) {
        this.addedBalance = addedBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }
}

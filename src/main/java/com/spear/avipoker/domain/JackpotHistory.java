package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.TableGameStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Entity
public class JackpotHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long tableGameId;

    @ManyToOne
    private User user;

    @Column
    private BigDecimal jackpotPrize;

    @Column
    private int weekNr;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTableGameId() {
        return tableGameId;
    }

    public void setTableGameId(Long tableGameId) {
        this.tableGameId = tableGameId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BigDecimal getJackpotPrize() {
        return jackpotPrize;
    }

    public void setJackpotPrize(BigDecimal jackpotPrize) {
        this.jackpotPrize = jackpotPrize;
    }

    public int getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(int weekNr) {
        this.weekNr = weekNr;
    }
}

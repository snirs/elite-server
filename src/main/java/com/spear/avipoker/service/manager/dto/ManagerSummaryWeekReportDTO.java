package com.spear.avipoker.service.manager.dto;

import java.math.BigDecimal;

/**
 * Created by Igor on 05/12/2020.
 */
public class ManagerSummaryWeekReportDTO {

    private String name;

    private Integer nrPlayers;

    private Integer pointsAvailable;

    private Integer pointsStart;

    private Integer pointsAdded;

    private Integer pointsSpent;

    private BigDecimal pointsDone;

    private BigDecimal myPlayersBalance;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getNrPlayers() {
        return nrPlayers;
    }

    public void setNrPlayers(Integer nrPlayers) {
        this.nrPlayers = nrPlayers;
    }


    public BigDecimal getPointsDone() {
        return pointsDone;
    }

    public void setPointsDone(BigDecimal pointsDone) {
        this.pointsDone = pointsDone;
    }

    public Integer getPointsAvailable() {
        return pointsAvailable;
    }

    public void setPointsAvailable(Integer pointsAvailable) {
        this.pointsAvailable = pointsAvailable;
    }

    public Integer getPointsStart() {
        return pointsStart;
    }

    public void setPointsStart(Integer pointsStart) {
        this.pointsStart = pointsStart;
    }

    public Integer getPointsAdded() {
        return pointsAdded;
    }

    public void setPointsAdded(Integer pointsAdded) {
        this.pointsAdded = pointsAdded;
    }

    public Integer getPointsSpent() {
        return pointsSpent;
    }

    public void setPointsSpent(Integer pointsSpent) {
        this.pointsSpent = pointsSpent;
    }

    public BigDecimal getMyPlayersBalance() {
        return myPlayersBalance;
    }

    public void setMyPlayersBalance(BigDecimal myPlayersBalance) {
        this.myPlayersBalance = myPlayersBalance;
    }
}

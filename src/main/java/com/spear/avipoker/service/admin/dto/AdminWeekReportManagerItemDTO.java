package com.spear.avipoker.service.admin.dto;

import java.math.BigDecimal;

public class AdminWeekReportManagerItemDTO {

    private String nickname;
    private String login;
    private int userId;
    private Integer numberOfPlayers;
    private BigDecimal weeklyStart;
    private BigDecimal pointsAvaiable;
    private BigDecimal totalCommission;
    private BigDecimal managerCommission;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getNumberOfPlayers() {
        return numberOfPlayers;
    }

    public void setNumberOfPlayers(Integer numberOfPlayers) {
        this.numberOfPlayers = numberOfPlayers;
    }

    public BigDecimal getWeeklyStart() {
        return weeklyStart;
    }

    public void setWeeklyStart(BigDecimal weeklyStart) {
        this.weeklyStart = weeklyStart;
    }

    public BigDecimal getPointsAvaiable() {
        return pointsAvaiable;
    }

    public void setPointsAvaiable(BigDecimal pointsAvaiable) {
        this.pointsAvaiable = pointsAvaiable;
    }

    public BigDecimal getTotalCommission() {
        return totalCommission;
    }

    public void setTotalCommission(BigDecimal totalCommission) {
        this.totalCommission = totalCommission;
    }

    public BigDecimal getManagerCommission() {
        return managerCommission;
    }

    public void setManagerCommission(BigDecimal managerCommission) {
        this.managerCommission = managerCommission;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}

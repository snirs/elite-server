package com.spear.avipoker.service.manager.dto;

public class ManagerUpdateUserWeekStartRequestDTO {

    private int userId;
    private Integer newWeekStart;
    private Boolean updateCurrentWeek;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getNewWeekStart() {
        return newWeekStart;
    }

    public void setNewWeekStart(Integer newWeekStart) {
        this.newWeekStart = newWeekStart;
    }

    public Boolean getUpdateCurrentWeek() {
        return updateCurrentWeek;
    }

    public void setUpdateCurrentWeek(Boolean updateCurrentWeek) {
        this.updateCurrentWeek = updateCurrentWeek;
    }
}

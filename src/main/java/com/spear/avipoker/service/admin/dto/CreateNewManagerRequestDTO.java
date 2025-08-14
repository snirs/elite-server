package com.spear.avipoker.service.admin.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class CreateNewManagerRequestDTO {

    @NotNull
    @Size(min = 3, max = 30)
    String login;

    @NotNull
    @Size(min = 3, max = 30)
    String nickname;

    @NotNull
    @Size(min = 6, max = 30)
    String password;

    @NotNull
    Integer weeklyStart;

//    @NotNull
//    Integer avatarId;

    @NotNull
    Integer percentFromCommission;

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getWeeklyStart() {
        return weeklyStart;
    }

    public void setWeeklyStart(Integer weeklyStart) {
        this.weeklyStart = weeklyStart;
    }

//    public Integer getAvatarId() {
//        return avatarId;
//    }
//
//    public void setAvatarId(Integer avatarId) {
//        this.avatarId = avatarId;
//    }

    public Integer getPercentFromCommission() {
        return percentFromCommission;
    }

    public void setPercentFromCommission(Integer percentFromCommission) {
        this.percentFromCommission = percentFromCommission;
    }
}

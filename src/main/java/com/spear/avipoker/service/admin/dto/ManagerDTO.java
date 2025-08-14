package com.spear.avipoker.service.admin.dto;

import com.spear.avipoker.config.Constants;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class ManagerDTO {


    private Long id;

    @NotBlank
    @Pattern(regexp = Constants.LOGIN_REGEX)
    @Size(min = 3, max = 50)
    private String login;

    @Size(max = 50)
    private String nickname;

    private Integer weeklyStart;

    private Integer percentFromCommission;

    private boolean enabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Integer getPercentFromCommission() {
        return percentFromCommission;
    }

    public void setPercentFromCommission(Integer percentFromCommission) {
        this.percentFromCommission = percentFromCommission;
    }

    public Integer getWeeklyStart() {
        return weeklyStart;
    }

    public void setWeeklyStart(Integer weeklyStart) {
        this.weeklyStart = weeklyStart;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

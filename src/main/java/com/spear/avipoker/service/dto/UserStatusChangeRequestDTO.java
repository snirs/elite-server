package com.spear.avipoker.service.dto;

import javax.validation.constraints.NotNull;

/**
 * Created by Igor on 07/12/2020.
 */
public class UserStatusChangeRequestDTO {

    @NotNull
    int userId;

    @NotNull
    boolean enabled;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

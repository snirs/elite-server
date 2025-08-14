package com.spear.avipoker.service.manager.dto;

/**
 * Created by Igor on 17/12/2020.
 */
public class ChangePasswordRequestDTO {

    private String managerPassword;
    private int userId;
    private String newUserPassword;


    public String getManagerPassword() {
        return managerPassword;
    }

    public void setManagerPassword(String managerPassword) {
        this.managerPassword = managerPassword;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNewUserPassword() {
        return newUserPassword;
    }

    public void setNewUserPassword(String newUserPassword) {
        this.newUserPassword = newUserPassword;
    }
}

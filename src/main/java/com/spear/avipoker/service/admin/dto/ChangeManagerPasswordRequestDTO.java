package com.spear.avipoker.service.admin.dto;

public class ChangeManagerPasswordRequestDTO {

    private String adminPassword;
    private int managerId;
    private String newManagerPassword;


    public String getAdminPassword() {
        return adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public int getManagerId() {
        return managerId;
    }

    public void setManagerId(int managerId) {
        this.managerId = managerId;
    }

    public String getNewManagerPassword() {
        return newManagerPassword;
    }

    public void setNewManagerPassword(String newManagerPassword) {
        this.newManagerPassword = newManagerPassword;
    }
}

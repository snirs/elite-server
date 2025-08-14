package com.spear.avipoker.service.dto;

/**
 * Created by Igor on 28/11/2020.
 */
public class ActiveUsersDTO {

    private int totalUsers;
    private int loggedInUsers;
    private int activeUsers;


    public int getTotalUsers() {
        return totalUsers;
    }

    public ActiveUsersDTO() {

    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getLoggedInUsers() {
        return loggedInUsers;
    }

    public void setLoggedInUsers(int loggedInUsers) {
        this.loggedInUsers = loggedInUsers;
    }
}

package com.spear.avipoker.domain;

import java.util.Date;

public class ReserveSeat {
    private int seatNum;
    private User user;
    private long timeReserved;

    public ReserveSeat(){

    }

    public ReserveSeat(int seatNum, User user) {
        this.seatNum = seatNum;
        this.user = user;
        this.timeReserved = new Date().getTime();
    }

    public int getSeatNum() {
        return seatNum;
    }

    public void setSeatNum(int seatNum) {
        this.seatNum = seatNum;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public long getTimeReserved() {
        return timeReserved;
    }

    public void setTimeReserved(long timeReserved) {
        this.timeReserved = timeReserved;
    }
}

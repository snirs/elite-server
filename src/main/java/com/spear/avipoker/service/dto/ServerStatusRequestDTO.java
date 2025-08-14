package com.spear.avipoker.service.dto;

import java.time.ZonedDateTime;

public class ServerStatusRequestDTO {

    private String dateTime; //fake polje, ne sluzi nicemu

    private String id;

    private int buildNumber; //aplikacija salje koja je verzija

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public int getBuildNumber() {
        return buildNumber;
    }

    public void setBuildNumber(int buildNumber) {
        this.buildNumber = buildNumber;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}

package com.spear.avipoker.service.dto;

public class ServerStatusDTO {

    public String status;
    public int version;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}

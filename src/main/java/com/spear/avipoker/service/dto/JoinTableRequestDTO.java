package com.spear.avipoker.service.dto;

public class JoinTableRequestDTO extends DefaultUserRequestDTO{

    private String entryCode;

    public String getEntryCode() {
        return entryCode;
    }

    public void setEntryCode(String entryCode) {
        this.entryCode = entryCode;
    }
}

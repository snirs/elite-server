package com.spear.avipoker.service.dto;


public class DefaultUserRequestDTO {
    private String gameUuid;
    private String tableUuid;

    public DefaultUserRequestDTO(){

    }

    public String getGameUuid() {
        return gameUuid;
    }

    public void setGameUuid(String gameUuid) {
        this.gameUuid = gameUuid;
    }

    public String getTableUuid() {
        return tableUuid;
    }

    public void setTableUuid(String tableUuid) {
        this.tableUuid = tableUuid;
    }
}

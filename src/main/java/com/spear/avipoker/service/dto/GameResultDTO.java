package com.spear.avipoker.service.dto;


import com.spear.avipoker.domain.enumeration.GameResultType;

/**
 * Created by Igor on 3/1/19.
 */
public class GameResultDTO {

    private GameResultType type;

    private String value;

    public GameResultDTO() {}

    public GameResultDTO(GameResultType type, String value){
        this.type = type;
        this.value = value;
    }

    public GameResultType getType() {
        return type;
    }

    public void setType(GameResultType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}

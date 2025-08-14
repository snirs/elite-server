package com.spear.avipoker.service.dto;

public class DoubleAllInDTO extends DefaultUserRequestDTO {

    private boolean doubleAllIn;

    public boolean isDoubleAllIn() {
        return doubleAllIn;
    }

    public void setDoubleAllIn(boolean doubleAllIn) {
        this.doubleAllIn = doubleAllIn;
    }
}

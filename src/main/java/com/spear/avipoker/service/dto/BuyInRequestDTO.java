package com.spear.avipoker.service.dto;

import java.math.BigDecimal;

public class BuyInRequestDTO extends DefaultUserRequestDTO {

    public BigDecimal buyIn;

    public BuyInRequestDTO(){

    }

    public BigDecimal getBuyIn() {
        return buyIn;
    }

    public void setBuyIn(BigDecimal buyIn) {
        this.buyIn = buyIn;
    }
}

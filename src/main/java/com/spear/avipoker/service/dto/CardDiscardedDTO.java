package com.spear.avipoker.service.dto;

public class CardDiscardedDTO extends DefaultUserRequestDTO{

    int cardId;

    public CardDiscardedDTO() {

    }

    public int getCardId() {
        return cardId;
    }

    public void setCardId(int cardId) {
        this.cardId = cardId;
    }
}

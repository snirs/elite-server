package com.spear.avipoker.domain.game.data;

import com.spear.avipoker.service.dto.WinnerUuidWithHandDTO;
import com.spear.avipoker.service.game.holdem.HandRanking;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class WinnerData {
    private HandRanking handRanking;
    private List<WinnerUuidWithHandDTO> winnersUuidWithHands;
    private BigDecimal potValue;
    private boolean secondCommunityCards = false;

    public WinnerData(boolean secondCommunityCards){
        this.potValue = BigDecimal.ZERO;
        winnersUuidWithHands = new ArrayList<>();
        this.secondCommunityCards = secondCommunityCards;
    }

    public WinnerData(BigDecimal potValue, boolean secondCommunityCards){
        this(secondCommunityCards);
        this.potValue = potValue;
    }

    public HandRanking getHandRanking() {
        return handRanking;
    }

    public void setHandRanking(HandRanking handRanking) {
        this.handRanking = handRanking;
    }

    public List<WinnerUuidWithHandDTO> getWinnersUuidWithHands() {
        return winnersUuidWithHands;
    }

    public void setWinnersUuidWithHands(List<WinnerUuidWithHandDTO> winnersUuidWithHands) {
        this.winnersUuidWithHands = winnersUuidWithHands;
    }

    public BigDecimal getPotValue() {
        return potValue;
    }

    public void setPotValue(BigDecimal potValue) {
        this.potValue = potValue;
    }

    public boolean isSecondCommunityCards() {
        return secondCommunityCards;
    }

    public void setSecondCommunityCards(boolean secondCommunityCards) {
        this.secondCommunityCards = secondCommunityCards;
    }
}

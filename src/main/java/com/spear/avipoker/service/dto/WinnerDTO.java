package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.CardRank;
import com.spear.avipoker.domain.enumeration.Ranking;
import com.spear.avipoker.domain.game.data.WinnerData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

//moze da ima vise winnera
public class WinnerDTO {

    private Ranking rank;
    private ArrayList<CardRank> highCardsRanks;
    private ArrayList<Card> cardsEvaluated;
    private List<WinnerUuidWithHandDTO> winnersUuid; //moze da ih ima vise, ako ih ima vise pot value se deli na ravnopravne delove
    private BigDecimal potValue;
    private int potIndex;
    private boolean secondCommunityCards = false;

    public WinnerDTO(WinnerData winnerData, int potIndex){
        if (winnerData.getHandRanking()!=null)
        {
            this.rank =  winnerData.getHandRanking().getRank();
            this.highCardsRanks = winnerData.getHandRanking().getHighCardsRanks();
            this.cardsEvaluated = winnerData.getHandRanking().getCardsEvaluated();
        }

        this.winnersUuid = winnerData.getWinnersUuidWithHands();
        this.potValue = winnerData.getPotValue();
        this.potIndex = potIndex;
        this.secondCommunityCards = winnerData.isSecondCommunityCards();
    }

    public Ranking getRank() {
        return rank;
    }

    public void setRank(Ranking rank) {
        this.rank = rank;
    }

    public ArrayList<CardRank> getHighCardsRanks() {
        return highCardsRanks;
    }

    public void setHighCardsRanks(ArrayList<CardRank> highCardsRanks) {
        this.highCardsRanks = highCardsRanks;
    }

    public ArrayList<Card> getCardsEvaluated() {
        return cardsEvaluated;
    }

    public void setCardsEvaluated(ArrayList<Card> cardsEvaluated) {
        this.cardsEvaluated = cardsEvaluated;
    }

    public List<WinnerUuidWithHandDTO> getWinnersUuid() {
        return winnersUuid;
    }

    public void setWinnersUuid(List<WinnerUuidWithHandDTO> winnersUuid) {
        this.winnersUuid = winnersUuid;
    }

    public BigDecimal getPotValue() {
        return potValue;
    }

    public void setPotValue(BigDecimal potValue) {
        this.potValue = potValue;
    }

    public int getPotIndex() {
        return potIndex;
    }

    public void setPotIndex(int potIndex) {
        this.potIndex = potIndex;
    }

    public boolean isSecondCommunityCards() {
        return secondCommunityCards;
    }

    public void setSecondCommunityCards(boolean secondCommunityCards) {
        this.secondCommunityCards = secondCommunityCards;
    }
}

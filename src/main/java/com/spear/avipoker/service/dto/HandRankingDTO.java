package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.CardRank;
import com.spear.avipoker.domain.enumeration.Ranking;
import com.spear.avipoker.service.game.holdem.HandRanking;

import java.util.ArrayList;

/**
 * Created by Igor on 20/11/2020.
 */
public class HandRankingDTO {

    private Ranking rank;
    private ArrayList<CardRank> highCardsRanks;
    private ArrayList<Integer> cardsEvaluated;

    public HandRankingDTO(HandRanking handRanking)
    {
        if (handRanking!=null) {
            this.rank = handRanking.getRank();
            this.highCardsRanks = handRanking.getHighCardsRanks();
            cardsEvaluated = new ArrayList<>();
            for (Card card : handRanking.getCardsEvaluated()) {
                cardsEvaluated.add(card.getId());
            }
        }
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

    public ArrayList<Integer> getCardsEvaluated() {
        return cardsEvaluated;
    }

    public void setCardsEvaluated(ArrayList<Integer> cardsEvaluated) {
        this.cardsEvaluated = cardsEvaluated;
    }
}

package com.spear.avipoker.service.dto;

import com.spear.avipoker.service.game.holdem.HandRanking;

import java.util.UUID;

/**
 * Created by Igor on 20/11/2020.
 */
public class WinnerUuidWithHandDTO {

    private UUID uuid;
    private HandRankingDTO handRanking;

    public WinnerUuidWithHandDTO(UUID uuid, HandRanking handRanking) {
        this.uuid = uuid;
        this.handRanking = new HandRankingDTO(handRanking);
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public HandRankingDTO getHandRanking() {
        return handRanking;
    }

    public void setHandRanking(HandRankingDTO handRanking) {
        this.handRanking = handRanking;
    }
}

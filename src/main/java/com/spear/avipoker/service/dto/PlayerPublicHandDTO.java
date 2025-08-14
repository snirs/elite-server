package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.game.data.PlayerData;

public class PlayerPublicHandDTO extends PlayerDTO {

    private long[] hand;
   // private boolean isWinner;
   // private long winingAmount;

    public PlayerPublicHandDTO(){

    }

    public PlayerPublicHandDTO(PlayerData playerData){
        super(playerData, false);
        this.hand =new long[playerData.getHand().size()];
        for( int i = 0; i<playerData.getHand().size();i++){
            this.hand[i] = playerData.getHand().get(i).getId();
        }
       // this.isWinner = playerData.isWinner();
       // this.winingAmount = playerData.getWiningAmount();
    }

    public long[] getHand() {
        return hand;
    }

    public void setHand(long[] hand) {
        this.hand = hand;
    }

//    public boolean isWinner() {
//        return isWinner;
//    }
//
//    public void setWinner(boolean winner) {
//        isWinner = winner;
//    }
//
//    public long getWiningAmount() {
//        return winingAmount;
//    }
//
//    public void setWiningAmount(long winingAmount) {
//        this.winingAmount = winingAmount;
//    }
}

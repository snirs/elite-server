package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.TableGameStatus;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Igor on 04/10/2020.
 * Objekat koji se emituje preko WebSocketa svim igracima i posmatracima
 */
public class TableGameDTO {

    private Timestamp timestamp;
    private String dateTime;
    private TableGameStatus gameState;
    private List<Integer> communityCards;
    private Integer pot;
    ArrayList<PlayerDTO> players;


    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss");


    public TableGameDTO(TableGameStatus gameState, ArrayList<Card> communityCards, Integer pot, ArrayList<PlayerDTO> players) {
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.dateTime = sdf.format(new Date());
        this.gameState = gameState;
        this.communityCards = communityCards.stream().map(Card::getId).collect(Collectors.toList());
        this.pot = pot;
        this.players = players;
    }

    public TableGameStatus getGameState() {
        return gameState;
    }

    public void setGameState(TableGameStatus gameState) {
        this.gameState = gameState;
    }

    public List<Integer> getCommunityCards() {
        return communityCards;
    }

    public void setCommunityCards(ArrayList<Integer> communityCards) {
        this.communityCards = communityCards;
    }

    public Integer getPot() {
        return pot;
    }

    public void setPot(Integer pot) {
        this.pot = pot;
    }

    public ArrayList<PlayerDTO> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<PlayerDTO> players) {
        this.players = players;
    }

    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("***********************" + System.lineSeparator()) ;
        sb.append("timestamp: " + timestamp + System.lineSeparator()) ;
        sb.append("dateTime: " + dateTime + System.lineSeparator()) ;
        sb.append("game status: " + gameState + System.lineSeparator()) ;
        if(this.communityCards.size()>0){
            sb.append("Community cards: " + communityCards.stream().map(Object::toString).collect(Collectors.joining(","))+ System.lineSeparator()) ;
        }

        if(this.pot!=null && this.pot>0){
            sb.append("Current Pot: " + this.pot + System.lineSeparator()) ;
        }

        if(this.players.size()==0){
            sb.append("No players at table" + System.lineSeparator()) ;
        }else {
            for(int i = 0; i<this.players.size(); i++){
                PlayerDTO currentPlayer = this.players.get(i);
                sb.append("player " +i+ ": " + currentPlayer.getUuid() + " seat number: " + currentPlayer.getSeatNumber()  + " bet amount: " + currentPlayer.getRoundBetAmount() + " is dealer " + currentPlayer.isDealer()  + System.lineSeparator()) ;
//                if (currentPlayer.getHand().size()>0){
//                    sb.append("Cards: " + currentPlayer.getHand().stream().map(Object::toString).collect(Collectors.joining(","))+ System.lineSeparator()) ;
//                }
            }
        }

        sb.append("***********************" + System.lineSeparator()) ;
        return  sb.toString();

    }
}

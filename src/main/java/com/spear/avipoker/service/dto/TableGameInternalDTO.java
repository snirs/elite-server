package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Game;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.TableGameStatus;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.domain.game.data.PotData;
import com.spear.avipoker.service.util.DateUtil;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.*;


/**
 * Created by Igor on 16/11/2020.
 *
 * Ovo je interna klasa koja cuva podatke o igri. Pre nego sto se sacuva u bazi treba pomocu mapera da se konvertuje u Entity klasu TableGame
 * Prilikom konverzije sve liste, osim lista igraca bice konvertovane u Json objekte
 * Lista igraca nam treba u posebnoj tabeli da bi mogli da pretrazujemo i filtriramo igre po izabranom igracu
 */
public class TableGameInternalDTO implements Cloneable {

    private Long id;
    private String uuid;
    private ZonedDateTime startedDateTime;
    private ZonedDateTime initializedDateTime;
    private int weekNr;
    private Game game;
    private CasinoTable casinoTable;
    private TableGameStatus state;
    private long startStateTime;
    private long stateExpectedDuration = 0;

    private BigDecimal amountForCommission;

    public ArrayList<Card> deck = new ArrayList<>();

    private Integer deckIndex;

    private  ArrayList<Card> communityCards;

    private  ArrayList<Card> secondCommunityCards;

    protected ArrayList<PotData> pots = new ArrayList<>();

    private BigDecimal roundPot;

    private Integer currentActivePlayerIndex;

    private ArrayList<PlayerData> players = new ArrayList<>();

    private ArrayList<PlayerData> newPlayers = new ArrayList<>();

    private ArrayList<PlayerData> playersToLeave = new ArrayList<>();

    private ArrayList<PlayerData> noFundsPlayers = new ArrayList<>();

    private Integer lastDealerSeatNum;

    private int handSize;
    
    private Integer stateCounter =0;
    
    private Integer smallBlind = 5;

    private Integer bigBlind = 10;
    
    private Integer numOfSeats = 5;

    private String tableType;
    
    private List<ActionInternalDTO> allPlayersActions;
    private List<ActionInternalDTO> publicActions;

    private Boolean potsLimitedAndCommissionCalculated = false;

    private Boolean flopPerformed = false; //da li je igrica prosla kroz Flop, ako zbog commission

    private Boolean cardsShown = false; //ako karte nisu otvorene, nema komisije, ako su otvorene, cak i u preflopu (all in) ima komisije

    public TableGameInternalDTO(){}


    public TableGameInternalDTO(CasinoTable casinoTable, String uuid, Game game, ZonedDateTime initializedDateTime, ZonedDateTime startedDateTime, int weekNr,  TableGameStatus state, ArrayList<Card> deck,
                                Integer deckIndex, ArrayList<Card> communityCards, ArrayList<PotData> pots, BigDecimal roundPot, Integer currentActivePlayerIndex,
                                Integer lastDealerSeatNum, int handSize, Integer stateCounter, Integer smallBlind, Integer bigBlind, Integer numOfSeats,
                                String tableType, BigDecimal amountForCommision, ArrayList<Card> secondCommunityCards, long startStateTime, long stateExpectedDuration) {
        this.casinoTable = casinoTable;
        this.uuid = uuid;
        //promene april 2021
        this.initializedDateTime = initializedDateTime;
        this.startedDateTime = startedDateTime;
        this.weekNr = weekNr;

       // this.dateTime = dateTime;
      //  this.weekNr = weekNr;
        this.game = game;
        this.state = state;
        this.deck = deck;
        this.deckIndex = deckIndex;
        this.communityCards = communityCards;
        this.pots = pots;
        this.roundPot = roundPot;
        this.currentActivePlayerIndex = currentActivePlayerIndex;
        this.lastDealerSeatNum = lastDealerSeatNum;
        this.handSize = handSize;
        this.stateCounter = stateCounter;

        this.smallBlind = smallBlind;
        this.bigBlind = bigBlind;
        this.numOfSeats = numOfSeats;


        this.players = new ArrayList<>();
        this.newPlayers = new ArrayList<>();
        this.playersToLeave = new ArrayList<>();
        this.tableType = tableType;
        this.amountForCommission = amountForCommision;
        this.secondCommunityCards = secondCommunityCards;
        this.startStateTime = startStateTime;
        this.stateExpectedDuration = stateExpectedDuration;
    }

    //postavlja datume i countere na nove vrednosti, brise id i ponasa se kao potpuno nova igra
    public void resetForNew(){
        this.setId(null);
        this.setInitializedDateTime(ZonedDateTime.now());
        //ovo se dodeljuje kad pocene igra
        this.setStartedDateTime(null);
        this.setWeekNr(0);
//        this.setWeekNr(DateUtil.getCurrentIsraeliWeekNr());
        this.setStateCounter(0);
        this.setUuid(UUID.randomUUID().toString());
        this.potsLimitedAndCommissionCalculated = false;
        this.flopPerformed = false;
        this.cardsShown = false;

    }
    @Override
    public Object clone(){
        TableGameInternalDTO tableGameInternalDTO = null;
        try {
            tableGameInternalDTO = (TableGameInternalDTO) super.clone();
        } catch (CloneNotSupportedException e) {
            tableGameInternalDTO = new TableGameInternalDTO(this.casinoTable,
                    this.getUuid(), this.getGame(), getInitializedDateTime(), getStartedDateTime(), getWeekNr(),  this.getState(),this.getDeck(),this.getDeckIndex(),
                    this.getCommunityCards(),this.getPots(), this.getRoundPot(),this.getCurrentActivePlayerIndex(),this.getLastDealerSeatNum(),
                    this.getHandSize(),this.getStateCounter(), this.getSmallBlind(),this.getBigBlind(),this.getNumOfSeats(), this.getTableType(),
                    this.getAmountForCommission(), this.getSecondCommunityCards(), this.getStartStateTime(), this.getStateExpectedDuration());
        }

        ArrayList<PlayerData> playersListClone = new ArrayList<>();
        Iterator<PlayerData> playersIterator = this.getPlayers().iterator();
        while(playersIterator.hasNext()) {
            PlayerData clone = (PlayerData) playersIterator.next().clone();
            clone.setId(null);
            playersListClone.add(clone);
        }
        tableGameInternalDTO.setPlayers(playersListClone);
        ArrayList<PlayerData> newPlayersListClone = new ArrayList<>();
        Iterator<PlayerData> newPlayersIterator = this.getNewPlayers().iterator();
        while(newPlayersIterator.hasNext()) {
            PlayerData clone = (PlayerData) newPlayersIterator.next().clone();
            clone.setId(null);
            newPlayersListClone.add(clone);
        }
        tableGameInternalDTO.setNewPlayers(newPlayersListClone);
        ArrayList<PlayerData> playersToLeaveListClone = new ArrayList<>();
        Iterator<PlayerData> playersToLeaveIterator = this.getPlayersToLeave().iterator();
        while(playersToLeaveIterator.hasNext()) {
            PlayerData clone = (PlayerData) playersToLeaveIterator.next().clone();
            clone.setId(null);
            playersToLeaveListClone.add(clone);
        }
        tableGameInternalDTO.setPlayersToLeave(playersToLeaveListClone);

        ArrayList<PlayerData> noFundsPlayersListClone = new ArrayList<>();
        Iterator<PlayerData> noFundsPlayersIterator = this.getNoFundsPlayers().iterator();
        while(noFundsPlayersIterator.hasNext()) {
            PlayerData clone = (PlayerData) noFundsPlayersIterator.next().clone();
            clone.setId(null);
            noFundsPlayersListClone.add(clone);
        }
        tableGameInternalDTO.setNoFundsPlayers(noFundsPlayersListClone);

        return tableGameInternalDTO;
    }

    public Boolean getFlopPerformed() {
        return flopPerformed;
    }

    public void setFlopPerformed(Boolean flopPerformed) {
        this.flopPerformed = flopPerformed;
    }

    public Boolean getCardsShown() {
        return cardsShown;
    }

    public void setCardsShown(Boolean cardsShown) {
        this.cardsShown = cardsShown;
    }

    public Boolean getPotsLimitedAndCommissionCalculated() {
        return potsLimitedAndCommissionCalculated;
    }

    public void setPotsLimitedAndCommissionCalculated(Boolean potsLimitedAndCommissionCalculated) {
        this.potsLimitedAndCommissionCalculated = potsLimitedAndCommissionCalculated;
    }

    public CasinoTable getCasinoTable() {
        return casinoTable;
    }

    public void setCasinoTable(CasinoTable casinoTable) {
        this.casinoTable = casinoTable;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

//    public ZonedDateTime getDateTime() {
//        return dateTime;
//    }
//
//    public void setDateTime(ZonedDateTime dateTime) {
//        this.dateTime = dateTime;
//    }
//
//    public int getWeekNr() {
//        return weekNr;
//    }
//
//    public void setWeekNr(int weekNr) {
//        this.weekNr = weekNr;
//    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public TableGameStatus getState() {
        return state;
    }

    public void setState(TableGameStatus state) {
        this.state = state;
    }

    public ArrayList<Card> getDeck() {
        return deck;
    }

    public void setDeck(ArrayList<Card> deck) {
        this.deck = deck;
    }

    public Integer getDeckIndex() {
        return deckIndex;
    }

    public void setDeckIndex(Integer deckIndex) {
        this.deckIndex = deckIndex;
    }

    public ArrayList<Card> getCommunityCards() {
        return communityCards;
    }

    public void setCommunityCards(ArrayList<Card> communityCards) {
        this.communityCards = communityCards;
    }

    public ArrayList<Card> getSecondCommunityCards() {
        return secondCommunityCards;
    }

    public void setSecondCommunityCards(ArrayList<Card> secondCommunityCards) {
        this.secondCommunityCards = secondCommunityCards;
    }

    public ArrayList<PotData> getPots() {
        return pots;
    }

    public void setPots(ArrayList<PotData> pots) {
        this.pots = pots;
    }

    public BigDecimal getRoundPot() {
        return roundPot;
    }

    public void setRoundPot(BigDecimal roundPot) {
        this.roundPot = roundPot;
    }

    public Integer getCurrentActivePlayerIndex() {
        return currentActivePlayerIndex;
    }

    public void setCurrentActivePlayerIndex(Integer currentActivePlayerIndex) {
        this.currentActivePlayerIndex = currentActivePlayerIndex;
    }

    public ArrayList<PlayerData> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<PlayerData> players) {
        this.players = players;
    }

    public ArrayList<PlayerData> getNewPlayers() {
        return newPlayers;
    }

    public void setNewPlayers(ArrayList<PlayerData> newPlayers) {
        this.newPlayers = newPlayers;
    }

    public ArrayList<PlayerData> getPlayersToLeave() {
        return playersToLeave;
    }

    public void setPlayersToLeave(ArrayList<PlayerData> playersToLeave) {
        this.playersToLeave = playersToLeave;
    }

    public Integer getLastDealerSeatNum() {
        return lastDealerSeatNum;
    }

    public void setLastDealerSeatNum(Integer lastDealerSeatNum) {
        this.lastDealerSeatNum = lastDealerSeatNum;
    }

    public int getHandSize() {
        return handSize;
    }

    public void setHandSize(int handSize) {
        this.handSize = handSize;
    }

    public Integer getStateCounter() {
        return stateCounter;
    }

    public void setStateCounter(Integer stateCounter) {
        this.stateCounter = stateCounter;
    }

    public Integer getSmallBlind() {
        return smallBlind;
    }

    public void setSmallBlind(Integer smallBlind) {
        this.smallBlind = smallBlind;
    }

    public Integer getBigBlind() {
        return bigBlind;
    }

    public void setBigBlind(Integer bigBlind) {
        this.bigBlind = bigBlind;
    }

    public Integer getNumOfSeats() {
        return numOfSeats;
    }

    public void setNumOfSeats(Integer numOfSeats) {
        this.numOfSeats = numOfSeats;
    }

    public List<ActionInternalDTO> getPublicActions() {
        return publicActions;
    }

    public void setPublicActions(List<ActionInternalDTO> publicActions) {
        this.publicActions = publicActions;
    }

    public List<ActionInternalDTO> getAllPlayersActions() {
        return allPlayersActions;
    }

    public void setAllPlayersActions(List<ActionInternalDTO> allPlayersActions) {
        this.allPlayersActions = allPlayersActions;
    }

    public List<ActionInternalDTO> addAction(ActionInternalDTO newAction)
    {
        if (allPlayersActions ==null)
            allPlayersActions = new ArrayList<>();
        allPlayersActions.add(newAction);
        if(newAction.isPublic()){
            publicActions.add(newAction);
        }
        return  allPlayersActions;

    }

    public String getTableType() {
        return tableType;
    }

    public void setTableType(String tableType) {
        this.tableType = tableType;
    }

    public ArrayList<PlayerData> getNoFundsPlayers() {
        return noFundsPlayers;
    }

    public void setNoFundsPlayers(ArrayList<PlayerData> noFundsPlayers) {
        this.noFundsPlayers = noFundsPlayers;
    }

    public BigDecimal getAmountForCommission() {
        return amountForCommission;
    }

    public void setAmountForCommission(BigDecimal amountForCommission) {
        this.amountForCommission = amountForCommission;
    }

    public long getStartStateTime() {
        return startStateTime;
    }

    public void setStartStateTime(long startStateTime) {
        this.startStateTime = startStateTime;
    }

    public long getStateExpectedDuration() {
        return stateExpectedDuration;
    }

    public void setStateExpectedDuration(long stateExpectedDuration) {
        this.stateExpectedDuration = stateExpectedDuration;
    }

    public ZonedDateTime getStartedDateTime() {
        return startedDateTime;
    }

    public void setStartedDateTime(ZonedDateTime startedDateTime) {
        this.startedDateTime = startedDateTime;
    }

    public ZonedDateTime getInitializedDateTime() {
        return initializedDateTime;
    }

    public void setInitializedDateTime(ZonedDateTime initializedDateTime) {
        this.initializedDateTime = initializedDateTime;
    }

    public int getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(int weekNr) {
        this.weekNr = weekNr;
    }
}

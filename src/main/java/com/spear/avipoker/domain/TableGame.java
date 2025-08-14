package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.TableGameStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;

@Entity
public class TableGame {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String uuid;


    @ManyToOne
    private CasinoTable casinoTable;

    @Column
    private ZonedDateTime initDateTime; //kad je inicijalozovana

    @Column
    private ZonedDateTime dateTime;   //kad je pocela - podeljene kartes

    @Column
    private Integer weekNr; //week nr kad je pocela

    @ManyToOne
    @JoinColumn(unique = true)
    private Game game;

    @Column
    private TableGameStatus state;

    //@Column
    //private String deckJson;

    @Column
    private String deck;

    @Column
    private Integer deckIndex;

    @Column
    private String communityCards;

//    @Column
//    private String communityCardsJson;

    @Column
    private String secondCommunityCards;

//    @Column
//    private String secondCommunityCardsJson;

    @Column
    private String potsJson;

    @Column
    private BigDecimal roundPot;

    @Column
    private Integer currentActivePlayerIndex;

    @OneToMany(mappedBy = "tableGame")
    private List<Player> players;

    @Column
    private Integer lastDealerSeatNum;

    @Column
    private int handSize;

    @Column
    private Integer stateCounter =0;

    @Column
    private Integer smallBlind = 5;

    @Column
    private Integer bigBlind = 10;

    @Column
    private String type;

    @Column
    private Integer numOfSeats = 5;

    @OneToMany
    @JoinColumn (name = "table_game_id", insertable = false, updatable = false)
    private List<PlayerAction> playersActions;

    @Column
    private BigDecimal totalBet = BigDecimal.valueOf(0);

    @Column
    private BigDecimal totalCommission = BigDecimal.valueOf(0);

    @Column
    private BigDecimal houseCommission = BigDecimal.valueOf(0);

    @Column
    private BigDecimal jackpotCommission = BigDecimal.valueOf(0);

    @Column
    private BigDecimal amountForCommission;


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

    public ZonedDateTime getInitDateTime() {
        return initDateTime;
    }

    public void setInitDateTime(ZonedDateTime initDateTime) {
        this.initDateTime = initDateTime;
    }

    public ZonedDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(ZonedDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public Integer getWeekNr() {
        return weekNr;
    }

    public void setWeekNr(Integer weekNr) {
        this.weekNr = weekNr;
    }

    public CasinoTable getCasinoTable() {
        return casinoTable;
    }

    public void setCasinoTable(CasinoTable casinoTable) {
        this.casinoTable = casinoTable;
    }
//
//    public Integer getWeekNr() {
//        return weekNr;
//    }
//
//    public void setWeekNr(Integer weekNr) {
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

//    public String getDeckJson() {
//        return deckJson;
//    }
//
//    public void setDeckJson(String deckJson) {
//        this.deckJson = deckJson;
//    }

    public String getDeck() {
        return deck;
    }

    public void setDeck(String deck) {
        this.deck = deck;
    }

    public Integer getDeckIndex() {
        return deckIndex;
    }

    public void setDeckIndex(Integer deckIndex) {
        this.deckIndex = deckIndex;
    }

    public String getCommunityCards() {
        return communityCards;
    }

    public void setCommunityCards(String communityCards) {
        this.communityCards = communityCards;
    }

    public String getSecondCommunityCards() {
        return secondCommunityCards;
    }

    public void setSecondCommunityCards(String secondCommunityCards) {
        this.secondCommunityCards = secondCommunityCards;
    }

    //    public String getCommunityCardsJson() {
//        return communityCardsJson;
//    }
//
//    public void setCommunityCardsJson(String communityCardsJson) {
//        this.communityCardsJson = communityCardsJson;
//    }
//
//    public String getSecondCommunityCardsJson() {
//        return secondCommunityCardsJson;
//    }
//
//    public void setSecondCommunityCardsJson(String secondCommunityCardsJson) {
//        this.secondCommunityCardsJson = secondCommunityCardsJson;
//    }

    public String getPotsJson() {
        return potsJson;
    }

    public void setPotsJson(String potsJson) {
        this.potsJson = potsJson;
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

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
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

    public List<PlayerAction> getPlayersActions() {
        return playersActions;
    }

    public void setPlayersActions(List<PlayerAction> playersActions) {
        this.playersActions = playersActions;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getTotalBet() {
        return totalBet;
    }

    public void setTotalBet(BigDecimal totalBet) {
        this.totalBet = totalBet;
    }

    public BigDecimal getTotalCommission() {
        return totalCommission;
    }

    public void setTotalCommission(BigDecimal totalCommission) {
        this.totalCommission = totalCommission;
    }

    public BigDecimal getHouseCommission() {
        return houseCommission;
    }

    public void setHouseCommission(BigDecimal houseCommission) {
        this.houseCommission = houseCommission;
    }

    public BigDecimal getJackpotCommission() {
        return jackpotCommission;
    }

    public void setJackpotCommission(BigDecimal jackpotCommission) {
        this.jackpotCommission = jackpotCommission;
    }

    public BigDecimal getAmountForCommission() {
        return amountForCommission;
    }

    public void setAmountForCommission(BigDecimal amountForCommission) {
        this.amountForCommission = amountForCommission;
    }
}

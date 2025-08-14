package com.spear.avipoker.domain.game.data;

import com.spear.avipoker.domain.enumeration.Card;
import com.spear.avipoker.domain.enumeration.PlayerGameRole;
import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.enumeration.PlayerType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.UUID;

public class PlayerData implements Comparable, Cloneable{

    //IGOR DODAO NOVA POLJA ZBOG POTREBE
    private Integer id; //id iz baze, preko mapera se dodeljuje kada se jednom sacuva obekat
    private String uuid;
    private boolean isWinner = false;

    private BigDecimal winAmount;
    private ArrayList<Card> bestHand;
    private int numDefaultAction;

    private long joinedTableTime;

    private int seatNumber;
    private PlayerGameActionType action;
    private int actionCount = 0;
    private UserData user;
    private PlayerGameRole role;
    private ArrayList<Card> hand;

    private PlayerType type;
    private BigDecimal betAmount; //koliko se ukupno kladio, bez obzira da li mu je ogranicen poslednji bet
    private BigDecimal amountForCommission; //limitiran iznos ako je ostao sam sa najvisom sumom
    private BigDecimal roundBetAmount; //limitiran iznos za round bet amount
    private BigDecimal roundBetAmountBeforeLimit; //ova vrednost se postavja ako je ogranicen round bet amount
    private BigDecimal actionAmount;
    private boolean hasPlayed;
    private boolean isDealer;
    private boolean isActivePlayer;
    private boolean isPrevActivePlayer;
    private boolean hasCards;
    private boolean hasDiscardCard;

    private String discardedCard;

    private String actionUuid;
    private long lastActionTime;
    private boolean hasPaidToPlayNext;
    private boolean hasPaidBigBlind;
    private boolean hasSentAddChipsRequest;

    private boolean doubleAllIn;
    private boolean askedForDouble;

    private BigDecimal gameStartAmount;

    public PlayerData(int seatNumber, UserData user) {

        this.uuid = UUID.randomUUID().toString();
        this.seatNumber = seatNumber;
        this.user = user;
        this.role = PlayerGameRole.NEW_PLAYER;
        this.action = PlayerGameActionType.NOT_DEFINED;
        this.actionUuid = UUID.randomUUID().toString();
        this.hand = new ArrayList<>();
        this.roundBetAmount = BigDecimal.ZERO;
        this.betAmount = BigDecimal.ZERO; //koliko se ukupno kladio u rundi
        this.hasPlayed = false;
        this.isActivePlayer = false;
        this.hasCards = false;
        this.isPrevActivePlayer = false;
        this.actionAmount = BigDecimal.ZERO;
        this.lastActionTime = new Date().getTime();
        this.hasPaidToPlayNext = false;
        this.hasPaidBigBlind = false;
        this.hasDiscardCard = false;
        this.discardedCard = "";
        this.hasSentAddChipsRequest = false;
        this.numDefaultAction = 0;
        this.joinedTableTime = new Date().getTime();
        this.doubleAllIn = false;
        this.askedForDouble = false;
    }

    public PlayerData(String uuid, int seatNumber, PlayerGameActionType action, UserData user, PlayerGameRole role, BigDecimal roundBetAmount, BigDecimal roundBetAmountBeforeLimit, BigDecimal actionAmount,
                      boolean hasPlayed, boolean isDealer, boolean isActivePlayer, boolean isPrevActivePlayer, boolean hasCards, boolean hasDiscardCard, String discardedCard,
                      String actionUuid, long lastActionTime, boolean hasPaidToPlayNext, boolean hasPaidBigBlind, BigDecimal amountForCommission, PlayerType type,
                      long joinedTableTime, boolean doubleAllIn, BigDecimal gameStartAmount, boolean askedForDouble) {
        this.uuid = uuid;
        this.seatNumber = seatNumber;
        this.user = user;
        this.role = role;
        this.action = action;
        this.actionUuid = actionUuid;
        this.hand = new ArrayList<>();
        this.roundBetAmount = roundBetAmount;
        this.roundBetAmountBeforeLimit = roundBetAmountBeforeLimit;
        this.hasPlayed = hasPlayed;
        this.isActivePlayer = isActivePlayer;
        this.hasCards = hasCards;
        this.isPrevActivePlayer = isPrevActivePlayer;
        this.actionAmount = actionAmount;
        this.lastActionTime = lastActionTime;
        this.isDealer = isDealer;
        this.hasDiscardCard = hasDiscardCard;
        this.discardedCard = discardedCard;
        this.hasPaidToPlayNext = hasPaidToPlayNext;
        this.hasPaidBigBlind = hasPaidBigBlind;
        this.amountForCommission = amountForCommission;
        this.type = type;
        this.joinedTableTime = joinedTableTime;
        this.doubleAllIn = doubleAllIn;
    }

    public String getUuid() {
        return uuid;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean isWinner() {
        return isWinner;
    }

    public void setWinner(boolean winner) {
        isWinner = winner;
    }



    public ArrayList<Card> getBestHand() {
        return bestHand;
    }

    public void setBestHand(ArrayList<Card> bestHand) {
        this.bestHand = bestHand;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public PlayerGameActionType getAction() {
        return action;
    }

    public void setAction(PlayerGameActionType action) {
        this.action = action;
        this.setActionUuid(UUID.randomUUID().toString());
    }

    public int getActionCount() {
        return actionCount;
    }

    public void setActionCount(int actionCount) {
        this.actionCount = actionCount;
    }

    public UserData getUser() {
        return user;
    }

    public void setUser(UserData user) {
        this.user = user;
    }

    public PlayerGameRole getRole() {
        return role;
    }

    public void setRole(PlayerGameRole role) {
        this.role = role;
    }

    public void addCardToHand(Card card){
        this.hand.add(card);
    }

    public void discardHand(){
        this.hand.clear();
        this.hand = new ArrayList<>();
    }

    @Override
    public int compareTo(Object playerData) {
        int seat=((PlayerData)playerData).getSeatNumber();
        return this.seatNumber-seat;
    }

    @Override
    public Object clone() {
        PlayerData playerData = null;
        try {
            playerData = (PlayerData) super.clone();
        } catch (CloneNotSupportedException e) {
            playerData = new PlayerData(
                    this.getUuid(), this.getSeatNumber(), this.getAction(),this.getUser(),this.getRole(), this.getRoundBetAmount(), this.getRoundBetAmountBeforeLimit(), this.getActionAmount(),
                    this.isHasPlayed(),this.isDealer(),this.isActivePlayer(),this.isPrevActivePlayer(),this.isHasCards(),this.isHasDiscardCard(), this.getDiscardedCard(),
                    this.getActionUuid(),this.getLastActionTime(),this.isHasPaidToPlayNext(),this.isHasPaidBigBlind(), this.getAmountForCommission(),
                    this.getType(), this.getJoinedTableTime(), this.isDoubleAllIn(),this.getGameStartAmount(), this.isAskedForDouble());
        }
        return playerData;
    }

    public BigDecimal getRoundBetAmountBeforeLimit() {
        return roundBetAmountBeforeLimit;
    }

    public void setRoundBetAmountBeforeLimit(BigDecimal roundBetAmountBeforeLimit) {
        this.roundBetAmountBeforeLimit = roundBetAmountBeforeLimit;
    }

    public ArrayList<Card> getHand() {
        return hand;
    }

    public void setHand(ArrayList<Card> hand) {
        this.hand = hand;
    }

    public BigDecimal getRoundBetAmount() {
        return roundBetAmount;
    }

    public void setRoundBetAmount(BigDecimal roundBetAmount) {
        this.roundBetAmount = roundBetAmount;
        //this.user.setAmount(  this.user.getAmount() - this.roundBetAmount);
    }

    public boolean isHasPlayed() {
        return hasPlayed;
    }

    public void setHasPlayed(boolean hasPlayed) {
        this.hasPlayed = hasPlayed;
    }

    public boolean isDealer() {
        return isDealer;
    }

    public void setDealer(boolean dealer) {
        isDealer = dealer;
    }

    public boolean isActivePlayer() {
        return isActivePlayer;
    }

    public void setActivePlayer(boolean activePlayer) {
        isActivePlayer = activePlayer;
    }

    public boolean isHasCards() {
        return hasCards;
    }

    public void setHasCards(boolean hasCards) {
        this.hasCards = hasCards;
    }

    public BigDecimal getActionAmount() {
        return actionAmount;
    }

    public void setActionAmount(BigDecimal actionAmount) {
        this.actionAmount = actionAmount;
    }

    public boolean isPrevActivePlayer() {
        return isPrevActivePlayer;
    }

    public void setPrevActivePlayer(boolean prevActivePlayer) {
        isPrevActivePlayer = prevActivePlayer;
    }

    public String getActionUuid() {
        return actionUuid;
    }

    public void setActionUuid(String actionUuid) {
        this.actionUuid = actionUuid;
    }

    public long getLastActionTime() {
        return lastActionTime;
    }

    public void setLastActionTime(long lastActionTime) {
        this.lastActionTime = lastActionTime;
    }

    public boolean isHasPaidToPlayNext() {
        return hasPaidToPlayNext;
    }

    public void setHasPaidToPlayNext(boolean hasPaidToPlayNext) {
        this.hasPaidToPlayNext = hasPaidToPlayNext;
    }

    public boolean isHasPaidBigBlind() {
        return hasPaidBigBlind;
    }

    public void setHasPaidBigBlind(boolean hasPaidBigBlind) {
        this.hasPaidBigBlind = hasPaidBigBlind;
    }

    public boolean isHasDiscardCard() {
        return hasDiscardCard;
    }



    public void setHasDiscardCard(boolean hasDiscardCard) {
        this.hasDiscardCard = hasDiscardCard;
    }

    public String getDiscardedCard() {
        return discardedCard;
    }

    public void setDiscardedCard(String discardedCard) {
        this.discardedCard = discardedCard;
    }

    public boolean isHasSentAddChipsRequest() {
        return hasSentAddChipsRequest;
    }

    public void setHasSentAddChipsRequest(boolean hasSentAddChipsRequest) {
        this.hasSentAddChipsRequest = hasSentAddChipsRequest;
    }



    public void setBetAmount(BigDecimal betAmount) {
        this.betAmount = betAmount;
        this.amountForCommission = betAmount;
    }

    public void addBetAmount(BigDecimal betAmount) {
        if(this.betAmount==null){
            this.betAmount = BigDecimal.ZERO;
        }
        this.betAmount = this.betAmount.add(betAmount);
        this.amountForCommission = this.betAmount;
    }

    public void setAmountForCommission(BigDecimal amountForCommission) {
        this.amountForCommission = amountForCommission;
    }

    public BigDecimal getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(BigDecimal winAmount) {
        this.winAmount = winAmount;
    }

    public BigDecimal getBetAmount() {
        return betAmount;
    }

    public BigDecimal getAmountForCommission() {
        return amountForCommission;
    }

    public PlayerType getType() {
        return type;
    }

    public void setType(PlayerType type) {
        this.type = type;
    }

    public int getNumDefaultAction() {
        return this.numDefaultAction;
    }

    public void setNumDefaultAction(int numDefaultAction) {
        this.numDefaultAction = numDefaultAction;
    }

    public void defaultActionDone(){
        this.numDefaultAction++;
    }

    public long getJoinedTableTime() {
        return joinedTableTime;
    }

    public void setJoinedTableTime(long joinedTableTime) {
        this.joinedTableTime = joinedTableTime;
    }

    public boolean isDoubleAllIn() {
        return doubleAllIn;
    }

    public void setDoubleAllIn(boolean doubleAllIn) {
        this.doubleAllIn = doubleAllIn;
    }

    public boolean isAskedForDouble() {
        return askedForDouble;
    }

    public void setAskedForDouble(boolean askedForDouble) {
        this.askedForDouble = askedForDouble;
    }

    public BigDecimal getGameStartAmount() {
        return gameStartAmount;
    }

    public void setGameStartAmount(BigDecimal gameStartAmount) {
        this.gameStartAmount = gameStartAmount;
    }
}

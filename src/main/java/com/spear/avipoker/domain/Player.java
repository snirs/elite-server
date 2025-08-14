package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.enumeration.PlayerGameRole;
import com.spear.avipoker.domain.enumeration.PlayerType;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Created by Igor on 13/11/2020.
 */
@Entity
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private TableGame tableGame;

    @ManyToOne
    private User user;

    private String uuid;

    private PlayerType type;

    private BigDecimal totalBet;

    private BigDecimal roundBetAmount;

    private BigDecimal roundBetAmountBeforeLimit;


    private boolean isWinner = false;

    private BigDecimal winAmount;

    private String bestHandJson; //

    //private String handJson; //karte koje je dobio na pocetku igre

    @Column
    private String hand;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private User manager;

    private int seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_enum")
    private PlayerGameActionType action;

    private String actionUuid;

    private long actionAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_enum")
    private PlayerGameRole role;

    private boolean hasPlayed;
    private boolean isDealer;
    private boolean isActivePlayer;
    private boolean isPrevActivePlayer;
    private boolean hasCards;
    private boolean hasDiscardCard;
    private String discardedCard;
    private long lastActionTime;
    private boolean hasPaidToPlayNext;
    private boolean hasPaidBigBlind;
    private BigDecimal amountForCommission;
    private BigDecimal gameStartAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUuid() {
        return uuid;
    }

    public TableGame getTableGame() {
        return tableGame;
    }

    public void setTableGame(TableGame tableGame) {
        this.tableGame = tableGame;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public PlayerType getType() {
        return type;
    }

    public void setType(PlayerType type) {
        this.type = type;
    }

    public BigDecimal getTotalBet() {
        return totalBet;
    }

    public void setTotalBet(BigDecimal totalBet) {
        this.totalBet = totalBet;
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
    }

    public String getActionUuid() {
        return actionUuid;
    }

    public void setActionUuid(String actionUuid) {
        this.actionUuid = actionUuid;
    }

    public long getActionAmount() {
        return actionAmount;
    }

    public void setActionAmount(long actionAmount) {
        this.actionAmount = actionAmount;
    }

    public PlayerGameRole getRole() {
        return role;
    }

    public void setRole(PlayerGameRole role) {
        this.role = role;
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

    public boolean isPrevActivePlayer() {
        return isPrevActivePlayer;
    }

    public void setPrevActivePlayer(boolean prevActivePlayer) {
        isPrevActivePlayer = prevActivePlayer;
    }

    public boolean isHasCards() {
        return hasCards;
    }

    public void setHasCards(boolean hasCards) {
        this.hasCards = hasCards;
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

    public BigDecimal getRoundBetAmount() {
        return roundBetAmount;
    }

    public void setRoundBetAmount(BigDecimal roundBetAmount) {
        this.roundBetAmount = roundBetAmount;
    }

    public boolean isWinner() {
        return isWinner;
    }

    public void setWinner(boolean winner) {
        isWinner = winner;
    }

    public BigDecimal getWinAmount() {
        return winAmount;
    }

    public void setWinAmount(BigDecimal winAmount) {
        this.winAmount = winAmount;
    }

    public String getBestHandJson() {
        return bestHandJson;
    }

    public void setBestHandJson(String bestHandJson) {
        this.bestHandJson = bestHandJson;
    }

//    public String getHandJson() {
//        return handJson;
//    }
//
//    public void setHandJson(String handJson) {
//        this.handJson = handJson;
//    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    public BigDecimal getAmountForCommission() {
        return amountForCommission;
    }

    public void setAmountForCommission(BigDecimal amountForCommission) {
        this.amountForCommission = amountForCommission;
    }

    public BigDecimal getGameStartAmount() {
        return gameStartAmount;
    }

    public void setGameStartAmount(BigDecimal gameStartAmount) {
        this.gameStartAmount = gameStartAmount;
    }

    public BigDecimal getRoundBetAmountBeforeLimit() {
        return roundBetAmountBeforeLimit;
    }

    public void setRoundBetAmountBeforeLimit(BigDecimal roundBetAmountBeforeLimit) {
        this.roundBetAmountBeforeLimit = roundBetAmountBeforeLimit;
    }

    public String getHand() {
        return hand;
    }

    public void setHand(String hand) {
        this.hand = hand;
    }
}

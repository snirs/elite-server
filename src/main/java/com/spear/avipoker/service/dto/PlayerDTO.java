package com.spear.avipoker.service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.enumeration.PlayerGameRole;
import com.spear.avipoker.domain.enumeration.PlayerType;
import com.spear.avipoker.domain.game.data.PlayerData;

import java.math.BigDecimal;
import java.util.UUID;

public class PlayerDTO {

    private String uuid;
    private int seatNumber;
    private PlayerGameActionType action;
    private int actionCount;
    private BigDecimal amount;
    private BigDecimal roundBetAmount; //
    private BigDecimal gameBetAmount;
    private BigDecimal actionAmount;
    private boolean isDealer;
    private boolean isActivePlayer;
    private boolean isPrevActivePlayer;
    private boolean hasDiscardedCard;
    private PlayerGameRole role;
    private PlayerType type;

    private Integer avatarId;
    private String country;
    private String nickname;
    private String login;
    private String actionUuid;
    private boolean hasSentAddChipsRequest;
    private boolean hasAskedForDouble;

    @JsonProperty
    private Boolean isAppleUser;


    public PlayerDTO(){

    }

    //lite vraca samo osnovne podatke, login uuid, i appleUser
    public PlayerDTO(PlayerData playerData, boolean lite){

        this.uuid = playerData.getUser().getUuid().toString();
        this.login = playerData.getUser().getLogin();
        this.actionCount = playerData.getActionCount();
        if (playerData.getUser().getUser().getAppleUser() !=null && playerData.getUser().getUser().getAppleUser()==true) {
            this.isAppleUser = true;
        }
        else {
            this.isAppleUser = false;
        }

        if (lite == false) {
            this.seatNumber = playerData.getSeatNumber();
            this.action = playerData.getAction();
            this.isDealer = playerData.isDealer();
            this.roundBetAmount = playerData.getRoundBetAmount();
            this.gameBetAmount = playerData.getBetAmount();
            this.role = playerData.getRole();
            this.avatarId = playerData.getUser().getAvatarId();
            this.country = playerData.getUser().getCountry();
            this.amount = playerData.getUser().getAmount();
            this.nickname = playerData.getUser().getNickname();
            this.isActivePlayer = playerData.isActivePlayer();
            this.isPrevActivePlayer = playerData.isPrevActivePlayer();
            this.actionAmount = playerData.getActionAmount();
            this.actionUuid = playerData.getActionUuid();
            this.hasDiscardedCard = playerData.isHasDiscardCard();
            this.hasSentAddChipsRequest = playerData.isHasSentAddChipsRequest();
            this.type = playerData.getType();
            this.hasAskedForDouble = playerData.isAskedForDouble();
        }
    }

    public BigDecimal getGameBetAmount() {
        return gameBetAmount;
    }

    public void setGameBetAmount(BigDecimal gameBetAmount) {
        this.gameBetAmount = gameBetAmount;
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

    public BigDecimal getRoundBetAmount() {
        return roundBetAmount;
    }

    public void setRoundBetAmount(BigDecimal roundBetAmount) {
        this.roundBetAmount = roundBetAmount;
    }

    public boolean isDealer() {
        return isDealer;
    }

    public void setDealer(boolean dealer) {
        isDealer = dealer;
    }

    public PlayerGameRole getRole() {
        return role;
    }

    public void setRole(PlayerGameRole role) {
        this.role = role;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getAvatarId() {
        return avatarId;
    }

    public void setAvatarId(Integer avatarId) {
        this.avatarId = avatarId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public boolean isActivePlayer() {
        return isActivePlayer;
    }

    public void setActivePlayer(boolean activePlayer) {
        isActivePlayer = activePlayer;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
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

    public boolean isHasDiscardedCard() {
        return hasDiscardedCard;
    }

    public void setHasDiscardedCard(boolean hasDiscardedCard) {
        this.hasDiscardedCard = hasDiscardedCard;
    }

    public boolean isHasSentAddChipsRequest() {
        return hasSentAddChipsRequest;
    }

    public void setHasSentAddChipsRequest(boolean hasSentAddChipsRequest) {
        this.hasSentAddChipsRequest = hasSentAddChipsRequest;
    }

    public PlayerType getType() {
        return type;
    }

    public void setType(PlayerType type) {
        this.type = type;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public boolean isHasAskedForDouble() {
        return hasAskedForDouble;
    }

    public void setHasAskedForDouble(boolean hasAskedForDouble) {
        this.hasAskedForDouble = hasAskedForDouble;
    }

    public boolean isAppleUser() {
        return isAppleUser;
    }

    public void setAppleUser(boolean appleUser) {
        isAppleUser = appleUser;
    }

    public int getActionCount() {
        return actionCount;
    }

    public void setActionCount(int actionCount) {
        this.actionCount = actionCount;
    }
}

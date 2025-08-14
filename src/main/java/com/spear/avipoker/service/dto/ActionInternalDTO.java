package com.spear.avipoker.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spear.avipoker.domain.enumeration.MessageType;
import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.enumeration.TableGameStatus;
import com.spear.avipoker.domain.game.data.PlayerData;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.UUID;

/**
 * Created by Igor on 16/11/2020.
 */
public class ActionInternalDTO {

    private Integer id;
    private String actionUuid = UUID.randomUUID().toString();
    private long dateTime;//trenutak u kome je izvrsena akcija
    private UUID userUuid;
    private long userId;
    private String userNickname;
    private TableGameStatus tableGameState;//u kom je stanju bila igra kada se desila akcija
    @JsonIgnore
    private PlayerGameActionType type; //pored tipova definisanih u ovoj klasi, moglo bi i JOINED i LEFT, da znamo u kom je trenutku otisao
    private BigDecimal amount;

    //da vi odgovaralo poljyu type u ChatMessage
    @JsonProperty("type")
    private MessageType messageType;
    private String message;
    private boolean isPublic; // cisto definisano za kasnije

    public ActionInternalDTO(){}

    public ActionInternalDTO(PlayerData player, TableGameStatus tableGameState, PlayerGameActionType type, BigDecimal amount) {
        this.dateTime = new Date().getTime();
        this.userUuid = player.getUser().getUuid();
        this.userId = player.getUser().getUser().getId();
        this.userNickname = player.getUser().getNickname();
        this.tableGameState = tableGameState;
        this.type = type;
        this.amount = amount;
        this.messageType = MessageType.SYSTEM_MESSAGE;
        this.isPublic = true;
        this.message = "";
        switch (type){
            case ALL_IN:
                this.message = "<user>"+player.getUser().getNickname()+"</user>" + " is ALL IN " +"<currency>"+ amount.toString()+"$</currency>";;
                break;
            case FOLD:
                this.message = "<user>"+player.getUser().getNickname()+"</user>" + " folded ";
                break;
            case CHECK:
                this.message = "<user>"+player.getUser().getNickname()+"</user>" + " checked ";
                break;
            case CALL:
                this.message = "<user>"+player.getUser().getNickname()+"</user>" + " called " +"<currency>"+ amount.toString()+ "$</currency>";
                break;
            case RAISE:
                this.message = "<user>"+player.getUser().getNickname()+"</user>" + " raised to " +"<currency>"+ amount.toString()+"$</currency>";
                break;

        }

    }

    public ActionInternalDTO(PlayerData player, TableGameStatus tableGameState, MessageType messageType, String message){
        this.userNickname = player.getUser().getNickname();
        this.dateTime = new Date().getTime();
        this.userUuid = player.getUser().getUuid();
        this.userId = player.getUser().getUser().getId();
        this.tableGameState = tableGameState;
        this.type = PlayerGameActionType.NOT_DEFINED;
        this.amount = BigDecimal.ZERO;
        this.messageType =messageType;
        this.message = message;
        this.isPublic = true;
    }

    public ActionInternalDTO(PlayerData player, TableGameStatus tableGameState, MessageType messageType, String message, boolean isPublic){
        this.userNickname = player.getUser().getNickname();
        this.dateTime = new Date().getTime();
        this.userUuid = player.getUser().getUuid();
        this.userId = player.getUser().getUser().getId();
        this.tableGameState = tableGameState;
        this.type = PlayerGameActionType.NOT_DEFINED;
        this.amount = BigDecimal.ZERO;
        this.messageType =messageType;
        this.message = message;
        this.isPublic = isPublic;
    }

    public ActionInternalDTO( TableGameStatus tableGameState, String message){
        this.userNickname = "";
        this.dateTime = new Date().getTime();
        this.userUuid = null;//UUID.fromString("");

        this.tableGameState = tableGameState;
        this.type = PlayerGameActionType.NOT_DEFINED;
        this.amount = BigDecimal.ZERO;
        this.messageType = MessageType.SYSTEM_MESSAGE;
        this.message = message;
        this.isPublic = true;
    }

    public String getActionUuid() {
        return actionUuid;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public long getDateTime() {
        return dateTime;
    }

    public void setDateTime(long dateTime) {
        this.dateTime = dateTime;
    }

    public UUID getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(UUID userUuid) {
        this.userUuid = userUuid;
    }

    public TableGameStatus getTableGameState() {
        return tableGameState;
    }

    public void setTableGameState(TableGameStatus tableGameState) {
        this.tableGameState = tableGameState;
    }

    public PlayerGameActionType getType() {
        return type;
    }

    public void setType(PlayerGameActionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }
}

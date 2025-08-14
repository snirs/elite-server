package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.MessageType;
import com.spear.avipoker.domain.enumeration.PlayerGameActionType;
import com.spear.avipoker.domain.enumeration.TableGameStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;

@Entity
public class PlayerAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String actionUuid;

    @Column
    private ZonedDateTime date;

    @Column
    private long userId;

    @Column
    private String userNickname;

    @Column
    private TableGameStatus tableGameState;

    @Column
    private PlayerGameActionType type;

    @Column
    private BigDecimal amount;

    @Column
    private MessageType messageType;

    @Column
    private String message;

    @ManyToOne
    private TableGame tableGame;

    @Column
    private boolean isPublic;

    public String getActionUuid() {
        return actionUuid;
    }

    public void setActionUuid(String actionUuid) {
        this.actionUuid = actionUuid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

//    public String getDate() {
//        return date;
//    }
//
//    public void setDate(String date) {
//        this.date = date;
//    }


    public ZonedDateTime getDate() {
        return date;
    }

    public void setDate(ZonedDateTime date) {
        this.date = date;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUserNickname() {
        return userNickname;
    }

    public void setUserNickname(String userNickname) {
        this.userNickname = userNickname;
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

    public TableGame getTableGame() {
        return tableGame;
    }

    public void setTableGame(TableGame tableGame) {
        this.tableGame = tableGame;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }
}

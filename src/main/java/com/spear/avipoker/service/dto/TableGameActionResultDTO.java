package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.CasinoTable;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by Igor on 11/21/19.
 */

public class TableGameActionResultDTO {

    private long gameId;//1 za Holdem itd...

    private String tableUuid; //uuid stola

    private String tableGameUuid; //svaka igra novi uuid

    private String lcUuid; //uuid koji se promeni u memoriji svaki put kada se promeni status locked ili entry code. to je transient polje u TableGame entitetu

    private Boolean tableLocked;

    private Date time;

    private String tableName;

    private long smallBlind;

    private long bigBlind;

    private String type;

    private int maxPlayers;
    private int minBuyIn;
    private int maxBuyIn;

    private List<GameResultDTO> gameResults;

    private BigDecimal jackpotPrize;

    private Integer jackpotMax;

    private String lastActionUuid;

    public TableGameActionResultDTO(CasinoTable casinoTable, String tableGameUuid) {
        this.time = new Date();

        this.tableGameUuid = tableGameUuid;

        this.lcUuid = casinoTable.getLockedChangeUuid();

        this.tableLocked = casinoTable.getLocked();

        this.tableUuid = casinoTable.getUuid();
        this.tableName = casinoTable.getName();
        this.gameId = casinoTable.getGame().getId();

        this.minBuyIn = casinoTable.getMinBuyIn();
        this.maxBuyIn = casinoTable.getMaxBuyIn();

        this.bigBlind = casinoTable.getBigBlind();
        this.smallBlind = casinoTable.getSmallBlind();
        this.type = casinoTable.getType().toString();
        this.jackpotPrize = casinoTable.getCurrentJackpot();
        this.jackpotMax = casinoTable.getJackpotMax();
        this.maxPlayers = casinoTable.getMaxPlayers();


        // this.lastActionUuid = lastActionUuid;
    }

    public TableGameActionResultDTO(CasinoTable casinoTable, String tableGameUuid,  String lastActionUuid) {
        this( casinoTable, tableGameUuid);
        this.lastActionUuid = lastActionUuid;
    }

    public String getLcUuid() {
        return lcUuid;
    }

    public long getGameId() {
        return gameId;
    }

    public void setGameId(long gameId) {
        this.gameId = gameId;
    }

    public String getTableUuid() {
        return tableUuid;
    }

    public void setTableUuid(String tableUuid) {
        this.tableUuid = tableUuid;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getTableGameUuid() {
        return tableGameUuid;
    }

    public void setTableGameUuid(String tableGameUuid) {
        this.tableGameUuid = tableGameUuid;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public String toString(){
        return String.format("gameId: %d, time: %s", getGameId(), getTime().toString());
    }

    public List<GameResultDTO> getGameResults() {
        return gameResults;
    }

    public void setGameResults(List<GameResultDTO> gameResults) {
        this.gameResults = gameResults;
    }

    public Boolean getTableLocked() {
        return tableLocked;
    }

    public long getSmallBlind() {
        return smallBlind;
    }

    public void setSmallBlind(long smallBlind) {
        this.smallBlind = smallBlind;
    }

    public long getBigBlind() {
        return bigBlind;
    }

    public void setBigBlind(long bigBlind) {
        this.bigBlind = bigBlind;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getJackpotPrize() {
        return jackpotPrize;
    }

    public void setJackpotPrize(BigDecimal jackpotPrize) {
        this.jackpotPrize = jackpotPrize;
    }

    public String getLastActionUuid() {
        return lastActionUuid;
    }

    public void setLastActionUuid(String lastActionUuid) {
        this.lastActionUuid = lastActionUuid;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getMinBuyIn() {
        return minBuyIn;
    }

    public void setMinBuyIn(int minBuyIn) {
        this.minBuyIn = minBuyIn;
    }

    public int getMaxBuyIn() {
        return maxBuyIn;
    }

    public void setMaxBuyIn(int maxBuyIn) {
        this.maxBuyIn = maxBuyIn;
    }

    public Integer getJackpotMax() {
        return jackpotMax;
    }

    public void setJackpotMax(Integer jackpotMax) {
        this.jackpotMax = jackpotMax;
    }
}
package com.spear.avipoker.service.dto;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.enumeration.CasinoTableStatus;

import java.util.ArrayList;
import java.util.List;

public class CasinoTableDTO {
    private int id;
    private String name;
    private Boolean locked;
    private String lcUuid;
    private int smallBlind;
    private int bigBlind;
    private String uuid;
    private String game;
    private int gameId;
    private int maxPlayers;
    private int activePlayers;
    private boolean active = false;
    private int minBuyIn;
    private int maxBuyIn;

    public static List<CasinoTableDTO> fromCasinoTables(List<CasinoTable> casinoTableList){
        List<CasinoTableDTO> result = new ArrayList<>();
        for (CasinoTable casinoTable: casinoTableList){
            result.add(new CasinoTableDTO(casinoTable));
        }
        return result;
    }

    public CasinoTableDTO(CasinoTable ct){

        this.id = ct.getId().intValue();
        this.name = ct.getName();
        this.smallBlind = ct.getSmallBlind();
        this.bigBlind = ct.getBigBlind();
        this.uuid = ct.getUuid();
        this.game = ct.getGame().getName();
        this.gameId = ct.getGame().getId().intValue();
        this.maxPlayers = ct.getMaxPlayers();
        this.activePlayers = ct.getNrActivePlayers();
        this.active = ct.getStatus() == CasinoTableStatus.ACTIVE ? true: false;
        this.locked = ct.getLocked();
        this.lcUuid = ct.getLockedChangeUuid();
        this.minBuyIn = ct.getMinBuyIn();
        this.maxBuyIn = ct.getMaxBuyIn();

        // this(ct.getId().intValue(), ct.getName(), ct.getSmallBlind(), ct.getBigBlind(), ct.getActionUuid(), ct.getGame().getName(), ct.getGame().getId().intValue(), ct.getMaxPlayers(), ct.getNrActivePlayers());
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSmallBlind() {
        return smallBlind;
    }

    public void setSmallBlind(int smallBlind) {
        this.smallBlind = smallBlind;
    }

    public int getBigBlind() {
        return bigBlind;
    }

    public void setBigBlind(int bigBlind) {
        this.bigBlind = bigBlind;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getActivePlayers() {
        return activePlayers;
    }

    public void setActivePlayers(int activePlayers) {
        this.activePlayers = activePlayers;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public Boolean getLocked() {
        return locked;
    }

    public void setLocked(Boolean locked) {
        this.locked = locked;
    }

    public String getLcUuid() {
        return lcUuid;
    }


}

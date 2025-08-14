package com.spear.avipoker.domain;

import com.spear.avipoker.domain.enumeration.CasinoTableStatus;
import com.spear.avipoker.domain.enumeration.CasinoTableType;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.UUID;

// svaki put kada se promeni locked ili entry code (set accessor) promeni su i lockedChangeUuid!!!
// ovo sluzi da signalizira aplikaciji da izbaci postojece igrace sa stola
@Entity
@javax.persistence.Table(name = "casino_table")
public class CasinoTable implements Comparable<CasinoTable> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String uuid = UUID.randomUUID().toString();

    @ManyToOne
    private Game game;

    @Column(name = "name")
    private String name;

    @Column
    private Boolean locked = false;

    @Column
    private String entryCode;

    @Column
    private Boolean isAppleTable = false;

    //uuid kje se menja kada se promeni status locked ili entry code u bazi. takodje se menja i prilikom restarta servera
    //sluzi da app prepozna da je promenjena lozinka i izbaci igraca iz scene (i prekine web sockete)
    @Transient
    private String lockedChangeUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private CasinoTableStatus status;

    @Column(name = "small_blind")
    private int smallBlind;

    @Column(name = "big_blind")
    private int bigBlind;

    @Column(name = "max_players")
    private int maxPlayers;

    @Column(name = "min_buy_in")
    private int minBuyIn;

    @Column(name = "max_buy_in")
    private int maxBuyIn;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private CasinoTableType type;

    @Column(name = "jackpot_min")
    private int jackpotMin = 400;

    @Column(name = "jackpot_max")
    private int jackpotMax = 600;

    @Column
    private BigDecimal currentJackpot;

    @Column
    private BigDecimal nextJackpot;

    //ne mora da se cuva u bazi posto se menja u memoriji cesto
    @Transient
    private int nrActivePlayers;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CasinoTableStatus getStatus() {
        return status;
    }

    public void setStatus(CasinoTableStatus status) {
        this.status = status;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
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

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getNrActivePlayers() {
        return nrActivePlayers;
    }

    public void setNrActivePlayers(int nrActivePlayers) {
        if (nrActivePlayers<0){
            System.out.println("stani ovde ne moze -1");
        }
        this.nrActivePlayers = nrActivePlayers;
    }

    public String getLockedChangeUuid() {
        if (lockedChangeUuid == null){
            lockedChangeUuid = UUID.randomUUID().toString();
        }
        return lockedChangeUuid;
    }

    public void setLockedChangeUuid(String lockedChangeUuid) {
        this.lockedChangeUuid = lockedChangeUuid;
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

    public CasinoTableType getType() {
        return type;
    }

    public void setType(CasinoTableType type) {
        this.type = type;
    }

    public int getJackpotMin() {
        return jackpotMin;
    }

    public void setJackpotMin(int jackpotMin) {
        this.jackpotMin = jackpotMin;
    }

    public int getJackpotMax() {
        return jackpotMax;
    }

    public void setJackpotMax(int jackpotMax) {
        this.jackpotMax = jackpotMax;
    }

    public BigDecimal getCurrentJackpot() {
        return currentJackpot;
    }

    public void setCurrentJackpot(BigDecimal currentJackpot) {
        this.currentJackpot = currentJackpot;
    }

    public BigDecimal getNextJackpot() {
        return nextJackpot;
    }

    public void setNextJackpot(BigDecimal nextJackpot) {
        this.nextJackpot = nextJackpot;
    }

    public Boolean getLocked() {
        return locked;
    }

    public void setLocked(Boolean locked) {
        //VAZNO MORA DA BUDE OVDE!!!!
        this.lockedChangeUuid = UUID.randomUUID().toString();
        this.locked = locked;
    }

    public String getEntryCode() {
        return entryCode;
    }

    public void setEntryCode(String entryCode) {
        //VAZNO MORA DA BUDE OVDE!!!!
        this.lockedChangeUuid = UUID.randomUUID().toString();
        this.entryCode = entryCode;
    }

    public Boolean getAppleTable() {
        return isAppleTable;
    }

    public void setAppleTable(Boolean appleTable) {
        isAppleTable = appleTable;
    }

    @Transient
    private long getGameId()
    {
        return getGame().getId();
    }
    @Override
    public int compareTo(CasinoTable o) {
        return Comparator.comparing(CasinoTable::getBigBlind)
                .thenComparing(CasinoTable::getGameId)
                .thenComparing(CasinoTable::getId)
                .compare(this, o);
    }
}

package com.spear.avipoker.service.impl.game.pineapple;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Game;
import com.spear.avipoker.domain.enumeration.*;
//import com.spear.avipoker.domain.game.data.JackpotData;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.domain.game.data.PotData;
import com.spear.avipoker.domain.game.data.WinnerData;
import com.spear.avipoker.service.dto.*;
import com.spear.avipoker.service.game.GameService;
import com.spear.avipoker.service.game.holdem.HandRanking;
import com.spear.avipoker.service.impl.game.GameServiceImpl;
import com.spear.avipoker.service.util.DateUtil;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Scope("prototype")
public class PineappleGameServiceImpl extends GameServiceImpl implements GameService {

    public PineappleGameServiceImpl(CasinoTable casinoTable) {
        super(casinoTable);
    }

    /**
     * Fix za Pineapple, ako kojim slucaj igrac posalje Call, Check ili Raise tokom FLOP-a a iz nekog razloga nije izbacio karte
     */
    @Override
    protected boolean onBeforePlayerAction(PlayerGameActionType actionType, BigDecimal callAmountValue, BigDecimal roundBetAmount, UserActionDTO userActionDTO, PlayerData currentPlayer) {

        //moze uvek da radi fold
        if (actionType == actionType.FOLD)
            return true;

        if(tableGame.getState()==TableGameStatus.FLOP){

            if (hasDiscarderCardInFlop(currentPlayer) == false) {
                return false;
            }
            //ne mora da znaci da ce izbaciti
           // checkAndDiscardCard(currentPlayer);
        }

        return true;
    }

    //za FLOP se pojavljuje dijalog da baci jednu kartu. ako krenu da raise u krug ostace 20 sec za sve akcije u flopu, ali neka ostane ovako za sada
    @Override
    public long getPlayerActionTime(){
        if (tableGame!=null && tableGame.getState() == TableGameStatus.FLOP )
            return super.DEFAULT_TIME_FOR_PLAYER_MOVE + 5000;
        else
            return super.DEFAULT_TIME_FOR_PLAYER_MOVE;
    }

    @Override
    public void initGame(Game game) {
        logger.info("initGame");
        this.tableGame = this.createNewTableGame(game);
        this.createDeck();
        this.emptySeats = new ArrayList<>();
        for (int i = 0; i<this.tableGame.getNumOfSeats(); i++){ //number of seats for a table
            this.emptySeats.add(i);
        }
        //this.jackpot = new JackpotData(getCasinoTable().getJackpotMin(),getCasinoTable().getJackpotMax());
        if (this.getCasinoTable().getNextJackpot()==null ||   this.getCasinoTable().getNextJackpot().compareTo(BigDecimal.valueOf(this.getCasinoTable().getJackpotMin())) < 0) {
            this.getCasinoTable().setNextJackpot(super.getRandomValueForNextJackpot(this.getCasinoTable()));
            super.casinoTableRepository.save(super.getCasinoTable());
        }

        if (this.turnTimer!=null){
            this.turnTimer.cancel();
        }

        this.turnTimer = null;
        this.currentWinnerResult = null;

        this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS, 100);

    }


    protected TableGameInternalDTO createNewTableGame(Game game){
        TableGameInternalDTO tableGame = new TableGameInternalDTO();
        tableGame.setId(null);
        tableGame.setUuid(UUID.randomUUID().toString());
        tableGame.setCasinoTable(this.getCasinoTable());
      // tableGame.setDateTime(ZonedDateTime.now());
        tableGame.setWeekNr(DateUtil.getCurrentIsraeliWeekNr());
        tableGame.setGame(game);
        tableGame.setPlayers(new ArrayList<>());
        tableGame.setPots(new ArrayList<>());
        PotData mainPot = new PotData();
        tableGame.getPots().add(mainPot);
        tableGame.setRoundPot(BigDecimal.ZERO);
        tableGame.setCommunityCards(new ArrayList<>());
        tableGame.setSecondCommunityCards(new ArrayList<>());
        tableGame.setNewPlayers(new ArrayList<>());
        tableGame.setPlayersToLeave(new ArrayList<>());
        tableGame.setNoFundsPlayers(new ArrayList<>());
        tableGame.setCurrentActivePlayerIndex(null);
        tableGame.setStateCounter(0);
        tableGame.setPublicActions(new ArrayList<>());
        tableGame.setAllPlayersActions(new ArrayList<>());
        tableGame.setLastDealerSeatNum(null);
        tableGame.setDeck(new ArrayList<>());
        tableGame.setDeckIndex(0);
        tableGame.setHandSize(3);

        return tableGame;
    }

    protected void createDeck(){
        this.tableGame.setDeck(new ArrayList<>());
        for(int i = 0; i<52; i++){
            this.tableGame.getDeck().add(Card.getById(i));
        }
        shuffleDeck();
    }

    protected void shuffleDeck(){
        Collections.shuffle(this.tableGame.getDeck());

        //   TEST ZA 2 IGRACA

        //tri karte prvog igraca
//        this.tableGame.getDeck().set(0,Card.ten_of_diamonds);
//        this.tableGame.getDeck().set(2,Card.jack_of_diamonds);
//        this.tableGame.getDeck().set(4,Card.ten_of_clubs);
//
//        //tri karte drugog igraca
//        this.tableGame.getDeck().set(1,Card.ace_of_hearts);
//        this.tableGame.getDeck().set(3,Card.four_of_diamonds);
//        this.tableGame.getDeck().set(5,Card.eight_of_hearts);
//
//        //community karte
//        this.tableGame.getDeck().set(7,Card.ten_of_hearts);
//        this.tableGame.getDeck().set(8,Card.jack_of_spades);
//        this.tableGame.getDeck().set(9,Card.six_of_diamonds);
//
//        this.tableGame.getDeck().set(11,Card.six_of_clubs);
//
//        this.tableGame.getDeck().set(13,Card.six_of_hearts);



//        //test za cetiri igraca
//        //tr karte za prvog igraca
//        this.tableGame.getDeck().set(0,Card.four_of_spades);
//        this.tableGame.getDeck().set(4,Card.five_of_hearts);
//        this.tableGame.getDeck().set(8,Card.three_of_hearts);
//
//        //tri karte drugog igraca
//        this.tableGame.getDeck().set(1,Card.eight_of_hearts);
//        this.tableGame.getDeck().set(5,Card.king_of_clubs);
//        this.tableGame.getDeck().set(9,Card.three_of_clubs);
//
//        //tri karte za treceg igraca
//        this.tableGame.getDeck().set(2,Card.three_of_spades);
//        this.tableGame.getDeck().set(6,Card.queen_of_clubs);
//        this.tableGame.getDeck().set(10,Card.king_of_diamonds);
//
//        //tri karte za cetvrtog igraca
//        this.tableGame.getDeck().set(3,Card.six_of_diamonds);
//        this.tableGame.getDeck().set(7,Card.ten_of_hearts);
//        this.tableGame.getDeck().set(11,Card.six_of_hearts);
//
//        //community karte
//        this.tableGame.getDeck().set(13,Card.queen_of_hearts);
//        this.tableGame.getDeck().set(14,Card.five_of_diamonds);
//        this.tableGame.getDeck().set(15,Card.two_of_clubs);
//
//        this.tableGame.getDeck().set(17,Card.six_of_spades);
//
//        this.tableGame.getDeck().set(19,Card.four_of_diamonds);
    }

    @Override
    protected int numOfPlayersThatCanPlayOrDiscard() {
        //ako igrac uradi leave, a preostali su all-in, ali nisu izbacili kartu, nemoj da saljes igru u showdown

        //if (this.tableGame.getState() == TableGameStatus.PREFLOP || )

        int num = 0;
        for (PlayerData playerData : this.tableGame.getPlayers()) {
            if(playerData.getAction()==PlayerGameActionType.FOLD){
                continue; //fold ne moze da igra
            }
            if (playerData.getAction()==PlayerGameActionType.ALL_IN && playerData.isHasDiscardCard()==true){
                continue;//isao je all-in i izbacio kartu
            }
            num++; //u ostalim slucajima moze da igra
        }
        return num;

    }

    protected void checkAndSetNext(){

        if(this.checkForEndRound()){//ako je kraj runde
            //iznivelisi potove i gurni novac u poslednji pot, ali ne radi komisiju i limit pota u ovom trenutku
            this.checkPots();

            this.cleanPrevActiveFlag();
            this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(false);
            this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setPrevActivePlayer(true);

            publishState(); // poslaji poslednju akciju

            if(this.numOfPlayersInGame()<2){ // ako je neko uradio FOLD ide na kraj

                cancelStateTimerIfNotNull();
                this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS,100);
                return;
            }else if(this.numOfPlayersThatCanPlay()<2){ // ako je neko uradio all in, idi na showdown
                if(this.tableGame.getState()!=TableGameStatus.PREFLOP){
                    if(this.tableGame.getState()==TableGameStatus.RIVER){
                        cancelStateTimerIfNotNull();
                        this.setStateAfterDelay(TableGameStatus.SHOWDOWN, 100); //ako je vec u river idi normalno
                    }else {
                        cancelStateTimerIfNotNull();
                        this.setStateAfterDelay(TableGameStatus.ALL_IN_DIALOG,100); /// ako je stanje ranije od river, postavi svima pitanje hoce li double all in
                    }
                    return;
                }

            }
            if(this.tableGame.getState()==TableGameStatus.PREFLOP){
                this.cleanPrevActiveFlag();
                this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(false);
                this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setPrevActivePlayer(true);
                this.setIndexOnFirstAfterDealer();
                while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction() == PlayerGameActionType.FOLD){
                    this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
                }
                this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);
            }


            switch (this.tableGame.getState()){
                case PREFLOP:
                    //pogledaj gore, u preflopu ne ide automatski novi igrac, vec to dialozi i default timeri menjaju
                    this.setStateAfterDelay(TableGameStatus.FLOP, 100);
                    break;
                case FLOP:
                    this.foundFirstActivePlayer();
                    this.setStateAfterDelay(TableGameStatus.TURN, 100);//???
                    break;
                case TURN:
                    this.foundFirstActivePlayer();
                    this.setStateAfterDelay(TableGameStatus.RIVER, 100);
                    break;
                case RIVER:
                    this.setStateAfterDelay(TableGameStatus.SHOWDOWN, 100);
                    break;
            }

        }else {
            this.setNewActivePlayer();
        }


    }

    protected boolean checkForEndRound(){
        boolean isEnd = true;
        for (PlayerData currentPlayer : this.tableGame.getPlayers()) {

            if(this.tableGame.getState()==TableGameStatus.FLOP){
                if (currentPlayer.getAction() == PlayerGameActionType.FOLD) {
                    //ovaj vise ne moze da igra, vidi za sledece
                    continue;
                }else if(currentPlayer.getAction() == PlayerGameActionType.ALL_IN){
                    if(!currentPlayer.isHasDiscardCard() && currentPlayer.getHand().size()==3){
                        isEnd = false;
                        break;
                    }else {
                        continue;
                    }

                }
            }else {
                if (currentPlayer.getAction() == PlayerGameActionType.FOLD || currentPlayer.getAction() == PlayerGameActionType.ALL_IN) {
                    //ovaj vise ne moze da igra, vidi za sledece
                    continue;
                }
            }
            //igor

            //proveri ovaj uslov dobro, ne radi kada igrac uradi fold
            if ((!(this.calculateCallAmount(currentPlayer).compareTo(BigDecimal.ZERO) == 0) || currentPlayer.getAction() == PlayerGameActionType.NOT_DEFINED
                    || !currentPlayer.isHasPlayed())) {
                // && (currentPlayer.getAction()!= PlayerGameActionType.FOLD || currentPlayer.getAction()!= PlayerGameActionType.ALL_IN) ){
                // && (currentPlayer.getAction()!= PlayerGameActionType.FOLD && currentPlayer.getAction()!= PlayerGameActionType.ALL_IN) ){

                isEnd = false;
                break;

            }
        }

        return isEnd;
    }

    protected void setState(TableGameStatus newState){
        String uuid = UUID.randomUUID().toString().substring(0,8);
        String stateTransition = tableGame.getState() + "->" + newState;

    //    logAdvanced("SET STATE " + uuid  +  " START " + stateTransition);
        gameLock.lock();
        try {
            logAdvanced("SET STATE " + uuid  +  " START IN LOCK " +stateTransition);
            this.tableGame.setState(newState);
            this.tableGame.setStartStateTime(new Date().getTime());
            this.tableGame.setStateExpectedDuration(0);

            int delay = 0;

            if (newState == TableGameStatus.PREFLOP ||
                    newState == TableGameStatus.FLOP ||
                    newState == TableGameStatus.RIVER ||
                    newState == TableGameStatus.TURN ||
                    newState == TableGameStatus.SHOWDOWN
                    )
                //hak kada radimo za reset
                if (this.tableGame.getPlayers() == null || this.tableGame.getPlayers().size() == 0) {
                    logger.error("reset hack");
                    return;
                }
            switch (newState) {
                case WAITING_FOR_PLAYERS:

                    updateCasinoTableFromDatabase();
                   // updateCasinoTableLockAndEntryCode();

                    TableGameInternalDTO newTableGame = (TableGameInternalDTO) this.tableGame.clone();
                    newTableGame.resetForNew();

                    this.tableGame = newTableGame;

                    if (this.tableGame.getPlayers().size() + this.tableGame.getNewPlayers().size() > 1) {
                        this.setStateAfterDelay(TableGameStatus.START_GAME, 1000);
                    }


                    break;
                case UNKNOWN:
                    try{
                        Optional<CasinoTable> oCasinoTableFormDB = casinoTableRepository.findById(this.getCasinoTable().getId());
                        logAdvanced("TABLE STATE UNKNOWN LOOP");
                        if (oCasinoTableFormDB.isPresent()) {
                            CasinoTable casinoTableFormDB = oCasinoTableFormDB.get();
                            if (casinoTableFormDB.getStatus() != CasinoTableStatus.ACTIVE) {
                                logAdvanced("STIL UNKNOWN");
                                this.setStateAfterDelay(TableGameStatus.UNKNOWN, 10000);
                            }
                            else if (casinoTableFormDB.getStatus() == CasinoTableStatus.ACTIVE){
                                logAdvanced("SWITCHNG FROM UNKNOWN TO WAITING FOR PLAYERS");
                                this.getCasinoTable().setStatus(casinoTableFormDB.getStatus());
                                this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS, 1000);
                            }

                            return;
                        }
                    }
                    catch (Exception ex){

                    }
                case START_GAME:
                    this.tableGame.setStartedDateTime(ZonedDateTime.now());
                    this.tableGame.setWeekNr(DateUtil.getCurrentIsraeliWeekNr());
                    try{
                        Optional<CasinoTable> oCasinoTableFormDB = casinoTableRepository.findById(this.getCasinoTable().getId());

                        if (oCasinoTableFormDB.isPresent()) {
                            CasinoTable casinoTableFormDB = oCasinoTableFormDB.get();
                            if (casinoTableFormDB.getStatus() != CasinoTableStatus.ACTIVE) {
                                this.getCasinoTable().setStatus(casinoTableFormDB.getStatus());
                                this.setStateAfterDelay(TableGameStatus.UNKNOWN, 50);
                                logAdvanced("START GAME ALI NIJE ACTIVAN CASINO TABLE");
                                logAdvanced("SET STATE " + uuid + " END " + stateTransition);
                                return;
                            }
                        }
                    }
                    catch (Exception ex){

                    }

//                    if(this.getCasinoTable().getStatus()!=CasinoTableStatus.ACTIVE){
//                        this.setStateAfterDelay(TableGameStatus.UNKNOWN,50);
//                        logAdvanced("START GAME ALI NIJE ACTIVAN CASINO TABLE");
//                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
//                        return;
//                    }

                    //IGOR QUICK AND DIRTY!!!
                    if (this.tableGame.getPlayers().size()+this.tableGame.getNewPlayers().size()<2)
                    {
                        this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS, 100);
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }




                    this.shuffleDeck();//promesaj deck

                    this.addMessage(new ActionInternalDTO(this.tableGame.getState(), ""));
                    this.tableGameUuid = UUID.randomUUID().toString();
                    this.tableGame.setCommunityCards(new ArrayList<>());
                    this.tableGame.setSecondCommunityCards(new ArrayList<>());
                    this.setUpPlayerRoles();//pomeri Dealer Button


                    for (PlayerData player : this.tableGame.getPlayers()) { // ako su neki igrali, promadji dealera i obrisi im role
                        //igor fix, zaostalo iz end game, cistitmo dodatno objekte
                        player.setHasCards(false);
                        player.setHasDiscardCard(false);
                        player.setDiscardedCard(null);

                    }


                    this.dealCards();// podeli karte igracima
                    for(PlayerData playerData: this.tableGame.getPlayers()){
                        this.publishStateOnUserUuid(playerData.getUser().getUuid().toString(),PlayerSignalType.NEW_GAME);
                    }

                    new java.util.Timer().schedule(
                            new java.util.TimerTask() {
                                @Override
                                public void run() {
                                    signalPlayerForCards(); //
                                }
                            },
                            200
                    );
                    delay = 3000;
                    this.tableGame.setStateExpectedDuration(delay);
                    this.setStateAfterDelay(TableGameStatus.PREFLOP, delay);//promeni stanje na PREFLOP
                    break;
                case PREFLOP:
                    if (this.tableGame.getCommunityCards().size() != 0) {
                        logger.error("invalid number of community cards");
                        return;
                    }
                    if (this.numOfPlayersInGame() < 2) {
                        publishState();
                        this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, 1000);
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }
                    this.minRaiseValue = BigDecimal.valueOf(this.tableGame.getBigBlind());
                    this.tableGame.setCurrentActivePlayerIndex((this.indexOfRole(PlayerGameRole.BIG_BLIND) + 1) % this.tableGame.getPlayers().size());//promadji ko je trenutni aktivan igrac
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);
                    if (this.turnTimer == null) {
                        this.runTurnTimer();
                    } else {
                        this.turnTimer.cancel();
                        this.turnTimer = null;
                        this.runTurnTimer();
                    }
                    this.publishStateOnUserUuid(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getUser().getUuid().toString(), PlayerSignalType.YOUR_TURN);


                    break;
                case FLOP:
                    //pamtimo da je igrica prosla kroz flop zbog provizije
                    this.tableGame.setFlopPerformed(true);
                    if (this.tableGame.getCommunityCards().size() != 0) {
                        logger.error("invalid number of community cards");
                        return;
                    }
                    this.minRaiseValue = BigDecimal.valueOf(this.tableGame.getBigBlind());
                    this.preparePlayersForNewTurn();
                    this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                    for (int i = 0; i < 3; i++) {
                        this.drawCommunityCard();
                    }
                    this.sendChatMessageForCommunityCards();
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    for (PotData potData : this.tableGame.getPots()) {
                        potData.setRoundValue(potData.getValue());
                        this.tableGame.setRoundPot(this.tableGame.getRoundPot().add(potData.getValue()));
                    }

                    this.cleanPrevActiveFlag();
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(false);
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setPrevActivePlayer(true);
                    this.setIndexOnFirstAfterDealer();
                    while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction() == PlayerGameActionType.FOLD){
                        this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
                    }
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);


                    //NE!!!!!
                    // this.signalPlayerToDiscardCard();
                    if (this.turnTimer == null) {
                        this.runTurnTimer();
                    } else {
                        this.turnTimer.cancel();
                        this.turnTimer = null;
                        this.runTurnTimer();
                    }
                    this.publishStateOnUserUuid(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getUser().getUuid().toString(), PlayerSignalType.YOUR_TURN);
                    break;
                case TURN:
                    if (this.tableGame.getCommunityCards().size() != 3) {
                        logger.error("invalid number of community cards");
                        return;
                    }
                case RIVER:
                    if (this.tableGame.getCommunityCards().size() < 3 || this.tableGame.getCommunityCards().size() >= 5) {
                        logger.error("invalid number of community cards");
                        return;
                    }
                    this.minRaiseValue =BigDecimal.valueOf( this.tableGame.getBigBlind());
                    this.preparePlayersForNewTurn();
                    this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                    this.drawCommunityCard();
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    this.sendChatMessageForCommunityCards();
                    for (PotData potData : this.tableGame.getPots()) {
                        potData.setRoundValue(potData.getValue());
                        this.tableGame.setRoundPot(this.tableGame.getRoundPot().add(potData.getValue()));
                    }
                    this.foundFirstActivePlayer();


                    //igor dodao
                    if (this.turnTimer == null) {
                        this.runTurnTimer();
                    } else {
                        this.turnTimer.cancel();
                        this.turnTimer = null;
                        this.runTurnTimer();
                    }
                    this.publishStateOnUserUuid(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getUser().getUuid().toString(), PlayerSignalType.YOUR_TURN);
                    break;
                case ALL_IN_DIALOG:

                    delay = DEFAULT_TIME_FOR_PLAYER_MOVE;
                    logger.debug("STANJE ALL_IN_DIALOG, PRELAZIM U SHOWDOWN ZA " + delay);
                    this.tableGame.setStateExpectedDuration(delay);
                   // this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, delay);
                    for(PlayerData playerData: this.tableGame.getPlayers()){
                        if(playerData.getAction()!=PlayerGameActionType.FOLD){
                            this.publishStateOnUserUuid(playerData.getUser().getUuid().toString(),PlayerSignalType.DOUBLE_DIALOG);
                        }
                    }
                    this.setStateAfterDelay(TableGameStatus.SHOWDOWN, delay);
                    break;
                case SHOWDOWN:
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    this.tableGame.setCardsShown(true);
                    //kraj igre, inivelisi potove i limitiraj na kraju, vrati pare ako treba
                    //this.checkPots(true);
                    limitOrDestroyPotsAndCalculateCommission();

                    int numberOfCommunityCards = this.tableGame.getCommunityCards().size();
                    if (numberOfCommunityCards > 5) {
                        logger.error("invalid number of community cards");
                        return;
                    }

                    delay = 1000 + 500 * (5 - numberOfCommunityCards);
                    if (numberOfCommunityCards < 5) {
                        if (numberOfCommunityCards == 0) {
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            for (int i = 0; i < 3; i++) {
                                this.drawCommunityCard();
                            }
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            this.drawCommunityCard();
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            this.drawCommunityCard();
                        } else if (numberOfCommunityCards == 3) {
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            this.drawCommunityCard();
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            this.drawCommunityCard();
                        } else {
                            this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                            this.drawCommunityCard();
                        }
                        this.sendChatMessageForCommunityCards();

                    }
                    if( this.isGameInDoubleAllIn() ){
                        delay += 3000 + 500 * (5 - numberOfCommunityCards);
                        for(int i = 0; i<numberOfCommunityCards;i++){
                            this.tableGame.getSecondCommunityCards().add(this.tableGame.getCommunityCards().get(i));
                        }

                        for (int i = 0; i < 5-numberOfCommunityCards; i++) {
                            this.drawDoubleCommunityCard();
                        }
                        this.sendChatMessageForDoubleCommunityCards();
                    }
                    this.sendChatMessageForPlayerCards();
                    for (PotData potData : this.tableGame.getPots()) {
                        potData.setRoundValue(potData.getValue());
                        this.tableGame.setRoundPot(this.tableGame.getRoundPot().add(potData.getValue()));
                    }
                    this.tableGame.setStateExpectedDuration(delay);
                    this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, delay);

                    break;
                case SHOW_WINNERS:

                    //ako smo u ovo stanje dosli bez showdowna, odradi samo ovo!!!!
                    if (tableGame.getPotsLimitedAndCommissionCalculated()==false){
                        limitOrDestroyPotsAndCalculateCommission();
                    }

                    BigDecimal currentJackpotValue= this.getCasinoTable().getCurrentJackpot();
                    int nrWinners = this.showPlayersCardsAndShowWinners();

                    //prvo da prikazemo poslednju akciju a onda za svakog pobednika 2 sekunde za animaciju
                    delay = 2200 + nrWinners * 4600;
                    if(this.getCasinoTable().getCurrentJackpot().compareTo(BigDecimal.ZERO)==0 && !(this.getCasinoTable().getCurrentJackpot().compareTo(currentJackpotValue)==0)){
                        delay+=6000;
                    }
                    this.tableGame.setStateExpectedDuration(delay);
                    this.publishData(this.currentWinnerResult);
                    this.setStateAfterDelay(TableGameStatus.END_GAME, delay);//4000

                    logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                    //ovo iznad publishuje state, izadji odavde
                    return;

                //break;
                case END_GAME:
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    this.saveAndPrepareForNextGame();
//                    for (PlayerData playerLeft : this.tableGame.getPlayersToLeave()) {
//                        this.emptySeats.add(playerLeft.getSeatNumber());
//                    }
                    this.checkAndFixAllSeats();
                    this.tableGame.setPlayersToLeave(new ArrayList<>());
                    this.tableGame.setCommunityCards(new ArrayList<>());
                    this.tableGame.setSecondCommunityCards(new ArrayList<>());
                    this.tableGame.setPots(new ArrayList<>());
                    PotData mainPot = new PotData();
                    this.tableGame.getPots().add(mainPot);
                    logAdvanced("START SETTING currentWinnerResult to null SetState Pineapple. line 521  ");
                    this.currentWinnerResult = null;
                    logAdvanced("END SETTING currentWinnerResult to null SetState Pineapple. line 523  ");
                    delay = 100;//1000
                    this.tableGame.setStateExpectedDuration(delay);
                    this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS, delay);
                    break;

            }


            publishState();

        }
        catch (Exception ex){
            logger.error("Error in set state: ", ex);

        }
        finally {
            gameLock.unlock();
        }

    }

    protected void signalPlayerToDiscardCard(){
        for (PlayerData playerData : this.tableGame.getPlayers()) {
            playerData.setHasDiscardCard(false);
            playerData.setDiscardedCard(null);
        }
        List<GameResultDTO> results = this.generateGameStateData();

        //dodaj signal za karte
        results.add(new GameResultDTO(GameResultType.SIGNAL_FOR_DISCARD, "true"));

    //    publishData(results);

    }

    protected void dealCards(){

        for (PlayerData player : this.tableGame.getPlayers()) {//nisam siguran da su svi izbacili karte
            player.discardHand();
        }
        int currentActive = this.indexOfRole(PlayerGameRole.SMALL_BLIND);
        this.tableGame.setDeckIndex(0);
        for( int j= 0; j<this.tableGame.getHandSize(); j++){
            for(int i=0; i<this.tableGame.getPlayers().size();i++){

                Card card = this.tableGame.getDeck().get(this.tableGame.getDeckIndex());
                this.tableGame.getPlayers().get(currentActive).addCardToHand(card);
                currentActive = (currentActive+1)%this.tableGame.getPlayers().size();
                this.tableGame.setDeckIndex(tableGame.getDeckIndex()+1);

            }

        }

        int i =0;
        for (PlayerData playerData:this.tableGame.getPlayers() ) {
            String playerCardsLog = "Player " + playerData.getUser().getLogin() + " cards: ";
            for( int j= 0; j<this.tableGame.getHandSize(); j++){
                playerCardsLog += playerData.getHand().get(j).toString() + ", ";
            }
            String message = "<user>"+playerData.getUser().getNickname() + "</user>"+ "'s starting hand: " + playerData.getHand().stream().map(Object::toString).collect(Collectors.joining(","));
            addMessage(new ActionInternalDTO(playerData, tableGame.getState(), MessageType.SYSTEM_MESSAGE, message, false));
            logger.debug(playerCardsLog);
        }

    }

    //za Pineapple lokovano u pozivu ove metode
    protected void defaultTurnAction(){
        gameLock.lock();
        try
        {
            logger.debug("Performing default action ");
            if (this.tableGame.getPlayers() != null && this.tableGame.getCurrentActivePlayerIndex() != null && this.tableGame.getPlayers().size() > this.tableGame.getCurrentActivePlayerIndex()) {
                PlayerData currentPlayer = this.tableGame.getPlayers().get(tableGame.getCurrentActivePlayerIndex());
                currentPlayer.defaultActionDone();
                if (this.tableGame.getState() == TableGameStatus.FLOP && currentPlayer.getAction() == PlayerGameActionType.ALL_IN && currentPlayer.isHasDiscardCard() && currentPlayer.getHand().size() == 2) {
                    currentPlayer.setHasPlayed(true); // nebi trebalo ovde da ulazi,ali cisto da se osiguram
                    this.checkAndSetNext();
                    return;
                }
                if (this.calculateCallAmount(currentPlayer).compareTo(BigDecimal.ZERO) == 0) {
                    currentPlayer.setAction(PlayerGameActionType.CHECK);
                    currentPlayer.setActionCount(currentPlayer.getActionCount() + 1);
                    currentPlayer.setActionAmount(BigDecimal.ZERO);
                    currentPlayer.setActionUuid(UUID.randomUUID().toString());

                } else {
                    currentPlayer.setRoundBetAmount(BigDecimal.ZERO);
                    currentPlayer.setAction(PlayerGameActionType.FOLD);
                    currentPlayer.setActionCount(currentPlayer.getActionCount() + 1);
                    currentPlayer.setActionAmount(BigDecimal.ZERO);
                    currentPlayer.setActionUuid(UUID.randomUUID().toString());
                }
                this.addMessage(new ActionInternalDTO(currentPlayer, this.tableGame.getState(), currentPlayer.getAction(), currentPlayer.getRoundBetAmount()));
                currentPlayer.setHasPlayed(true);
                this.checkAndSetNext();
            }
        }
        finally {
            gameLock.unlock();;
        }



    }

    protected void preparePlayersForNewTurn(){
        //this.currentBet = 0;
        for (PotData potData : this.tableGame.getPots()) {
            potData.setCurrentBet(BigDecimal.ZERO);
        }
        for (PlayerData currentPlayer : tableGame.getPlayers()) {
            if (currentPlayer.getAction() != PlayerGameActionType.FOLD && currentPlayer.getAction() != PlayerGameActionType.ALL_IN) {
                currentPlayer.setHasPlayed(false);
                currentPlayer.setAction(PlayerGameActionType.NOT_DEFINED);
                currentPlayer.setActionUuid(UUID.randomUUID().toString());
                currentPlayer.setActivePlayer(false);
            }
            if(this.tableGame.getState()==TableGameStatus.FLOP || currentPlayer.getAction() == PlayerGameActionType.ALL_IN){
                currentPlayer.setActivePlayer(false);
                currentPlayer.setHasPlayed(false);
            }
            currentPlayer.setRoundBetAmount(BigDecimal.ZERO);

        }
    }

    protected void drawCommunityCard(){
        this.tableGame.getCommunityCards().add(this.tableGame.getDeck().get(this.tableGame.getDeckIndex()));
        this.tableGame.setDeckIndex(tableGame.getDeckIndex()+1);

        String communityCardsString = "Community cards: ";
        for (Card card: this.tableGame.getCommunityCards()){

            communityCardsString += card.toString() + ", ";

        }
        logger.debug(communityCardsString);

    }

    protected void drawDoubleCommunityCard(){
        this.tableGame.getSecondCommunityCards().add(this.tableGame.getDeck().get(this.tableGame.getDeckIndex()));
        this.tableGame.setDeckIndex(tableGame.getDeckIndex()+1);
    }

    protected void setNewActivePlayer(){

        this.cleanPrevActiveFlag();
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(false);
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setPrevActivePlayer(true);

        if(this.numOfPlayersInGame()<2){ // ako je neko uradio fold idi na kraj i posalji tu akciju
            //kraj igre, inivelisi potove i limitiraj na kraju, vrati pare ako treba
            this.checkPots();
            publishState();
            this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS,100);
            return;
        }

        this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
        if(this.tableGame.getState()==TableGameStatus.FLOP){
            while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.FOLD ||
                    (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN &&
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).isHasDiscardCard() &&
                    this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getHand().size()==2) ){
                        if(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){
                            this.checkPotValueForPlayer(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()));
                        }

                        this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
                    }
        }else {
            while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.FOLD || this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){
                if(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){
                    this.checkPotValueForPlayer(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()));
                }

                this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
            }
        }

        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);
        if(this.turnTimer==null){
            this.runTurnTimer();
        }else {
            this.turnTimer.cancel();
            this.turnTimer = null;
            this.runTurnTimer();
        }
        this.publishStateOnUserUuid(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getUser().getUuid().toString(),PlayerSignalType.YOUR_TURN);

        publishState();

    }

    protected int showPlayersCardsAndShowWinners(){

        int nrWinners = 0;

        List<GameResultDTO> results = this.generateGameStateData();
        for (int index=0; index<  this.tableGame.getPots().size();index++) {
            PotData potData = this.tableGame.getPots().get(index);
            WinnerData winnerData = this.determineWinner(potData, this.tableGame.getCommunityCards(), false);
            if(this.isGameInDoubleAllIn()){
                winnerData.setPotValue(winnerData.getPotValue().divide(BigDecimal.valueOf(2).setScale(2,BigDecimal.ROUND_HALF_EVEN),2, RoundingMode.HALF_UP));
                this.updateUserAmount(winnerData);
                results.add(this.winningDataToResult(winnerData, index, GameResultType.WINNER));
                WinnerData doubleWinnerData = this.determineWinner(potData, this.tableGame.getSecondCommunityCards(), true);
                doubleWinnerData.setPotValue(doubleWinnerData.getPotValue().divide(BigDecimal.valueOf(2).setScale(2,BigDecimal.ROUND_HALF_EVEN),2, RoundingMode.HALF_UP));
                this.updateUserAmount(doubleWinnerData);
                results.add(this.winningDataToResult(doubleWinnerData, index, GameResultType.WINNER));

                nrWinners += doubleWinnerData.getWinnersUuidWithHands().size();

            }else {
                this.updateUserAmount(winnerData);
                results.add(this.winningDataToResult(winnerData, index, GameResultType.WINNER));
            }

            logger.debug("--------------------------");
            logger.debug("pot value: " +winnerData.getPotValue());
            if(winnerData.getWinnersUuidWithHands().size()!=0){
                for(int i = 0; i<winnerData.getWinnersUuidWithHands().size(); i++){
                    UUID winnerUuid = winnerData.getWinnersUuidWithHands().get(i).getUuid();
                    logger.debug(i+ " winner uuid: " +winnerUuid.toString());

                    nrWinners ++;
                }

            }

            logger.debug("winner hand string: " + winnerData.getHandRanking().toString());
            logger.debug("hand rank: " + winnerData.getHandRanking().getRank());
            if(winnerData.getHandRanking().getHighCardsRanks().size()>0){
                logger.debug("hand card order: " + winnerData.getHandRanking().getHighCardsRanks().stream().map(Object::toString).collect(Collectors.joining(",")));
            }



            logger.debug("--------------------------");
            //AKO JE DZEKPOT PUN NE TREBA DA DODAJE, JACKPOT COMMISION KOJI OVDE DOLAZI TREBA DA BUDE 0, A KUCA DA DOBIJA TAJ PROCENAT
            this.addToJackpotValue(getCasinoTable(), potData.getJackpotCommission());
            //this.jackpot.addToValue(potData.getJackpotCommission());
        }

        PlayerData jackpotWinner = this.checkForJackpotWinner();
        if(jackpotWinner!=null){
            results.add(this.jackpotDataToResult(jackpotWinner, GameResultType.JACKPOT_WINNER));
            this.saveAndResetJackpot(jackpotWinner, tableGame.getWeekNr());
        }
        logAdvanced("START SETTING currentWinnerResult TO ZERO showPlayerCardsAndShowWinners Pineapple. line 753  ");
        this.currentWinnerResult = results;
        logAdvanced("END SETTING currentWinnerResult TO ZERO showPlayerCardsAndShowWinners Pineapple. line 755  ");
        return nrWinners;
    }

    protected WinnerData determineWinner(PotData potData, ArrayList<Card> communityCards, boolean secondCommunityCards){
        BigDecimal winnerValue = potData.getValue().subtract(potData.getCommission());
        if(potData.getPlayersUuid().size()==1){
            winnerValue = potData.getValue();
        }
        WinnerData winnerData = new WinnerData(winnerValue, secondCommunityCards);
        List<WinnerUuidWithHandDTO> winnersUuid = new ArrayList<>();
        HandRanking highestRanking = null;
        int numOfActiveInPot = 0;

        logger.debug("--------------------------");
        logger.debug("pot value: " +potData.getValue());
        if(communityCards.size()>0){
            logger.debug("community cards: " + communityCards.stream().map(Object::toString).collect(Collectors.joining(",")));
        }
        for (int i = 0; i<potData.getPlayersUuid().size();i++){
            for (PlayerData playerData : this.tableGame.getPlayers()) {

                if (playerData.getUser().getUuid().equals(potData.getPlayersUuid().get(i)) && playerData.getAction() != PlayerGameActionType.FOLD) {
                    numOfActiveInPot++;
                    logger.debug("-------*****************------");
                    logger.debug("player in pot: " +playerData.getUser().getLogin() + " with UUID: " + playerData.getUser().getUuid());
                    logger.debug("player cards: " + playerData.getHand().stream().map(Object::toString).collect(Collectors.joining(",")));
                    ArrayList<Card> cards = new ArrayList<>();
                    cards.addAll(playerData.getHand());

                    cards.addAll(communityCards);

                    HandRanking hr = HandRanking.evaluate(cards);

                    //igor promena bilo je >=0
                    if (highestRanking == null || hr.compareTo(highestRanking) > 0) {
                        winnersUuid = new ArrayList<>();
                        winnersUuid.add(new WinnerUuidWithHandDTO(playerData.getUser().getUuid(),hr));
                        highestRanking = hr;
                    } else if (hr.compareTo(highestRanking) == 0) {//2 ili vise pobednika
                        highestRanking = hr;
                        winnersUuid.add(new WinnerUuidWithHandDTO(playerData.getUser().getUuid(),hr));
                    }
                    if(winnerData!=null){
                        if(winnersUuid.size()!=0){
                            logger.debug("current winners uuid: " + winnersUuid.toString());
                        }
                        if(highestRanking!=null){
                            logger.debug("current winner hand string: " + highestRanking.toString());
                            logger.debug("current hand rank: " + highestRanking.getRank());
                            if(highestRanking.getHighCardsRanks().size()>0){
                                logger.debug("current hand card order: " +highestRanking.getHighCardsRanks().stream().map(Object::toString).collect(Collectors.joining(",")));
                            }
                        }


                    }

                    logger.debug("-------*****************------");
                }

            }
        }
        winnerData.setHandRanking(highestRanking);
        winnerData.setWinnersUuidWithHands(winnersUuid);
        if(numOfActiveInPot<2){
            winnerData.setHandRanking(new HandRanking(Ranking.AUTO_WIN));
        }
        return winnerData;
    }

    protected void updateUserAmount(WinnerData winnerData){
        for (WinnerUuidWithHandDTO uuidWithHand: winnerData.getWinnersUuidWithHands()) {
            for (PlayerData player : this.tableGame.getPlayers()) {
                if(player.getUser().getUuid().equals(uuidWithHand.getUuid())){
                    BigDecimal winAmount = winnerData.getPotValue().divide(BigDecimal.valueOf(winnerData.getWinnersUuidWithHands().size()),2, RoundingMode.HALF_UP);
                    String message;
                    if(winnerData.getHandRanking()==null || winnerData.getHandRanking().getRank() == Ranking.AUTO_WIN){
                        message = "<winner>"+ player.getUser().getNickname()+"</winner>" + " wins " + "<currency>"+ winAmount + "$</currency>";
                    }else {
                        List<Card> cards = new ArrayList<>();
                        boolean checkColor = winnerData.getHandRanking().getFlushSuit() !=null && (winnerData.getHandRanking().getRank() == Ranking.FLUSH || winnerData.getHandRanking().getRank() == Ranking.STRAIGHT_FLUSH);
                        for(CardRank rank: winnerData.getHandRanking().getHighCardsRanks()){
                            for(Card card: winnerData.getHandRanking().getCardsEvaluated()){


                                if (checkColor)
                                {
                                    if (card.getRank() == rank && card.getSuit() == winnerData.getHandRanking().getFlushSuit()) {

                                        cards.add(card);
                                    }
                                }
                                else {
                                    if (card.getRank() == rank) {
                                        cards.add(card);
                                    }
                                }
                            }
                        }
                        message =  "<winner>"+player.getUser().getNickname()+"</winner>" + " won a pot of " + "<currency>"+ winAmount + "$</currency>" +  " with " + winnerData.getHandRanking().getRank().toString() + " " + cards.stream().map(Object::toString).collect(Collectors.joining(","));

//                        List<Card> cards = new ArrayList<>();
//                        for(CardRank rank: winnerData.getHandRanking().getHighCardsRanks()){
//                            for(Card card: winnerData.getHandRanking().getCardsEvaluated()){
//                                if(card.getRank()==rank){
//                                    cards.add(card);
//                                }
//                            }
//                        }
//                        message =  "<winner>"+player.getUser().getNickname()+"</winner>" + " won a pot of " + "<currency>"+ winAmount + "$</currency>" +  " with " + winnerData.getHandRanking().getRank().toString() +  " " + cards.stream().map(Object::toString).collect(Collectors.joining(","));
//                        //message = player.getUser().getNickname() + " won a pot of " + winAmount +  " with " + winnerData.getHandRanking().toString();

                    }
                    this.addMessage(new ActionInternalDTO(player,this.tableGame.getState(),MessageType.SYSTEM_MESSAGE,message));
                    player.getUser().addAmount(winAmount);
                    if (player.getWinAmount() == null) {
                        player.setWinAmount(winAmount);
                    }
                    else {
                        player.setWinAmount(player.getWinAmount().add(winAmount));
                    }
                    player.setWinner(true);
                    this.publishStateOnUserUuid(player.getUser().getUuid().toString(), PlayerSignalType.YOU_WON);
                    break;
                }

            }
        }

    }

    private boolean hasDiscarderCardInFlop(PlayerData currentPlayer)
    {
        gameLock.lock();
        try {
            if(tableGame.getState()==TableGameStatus.FLOP){
                if(!currentPlayer.isHasDiscardCard() && currentPlayer.getHand()!=null &&  currentPlayer.getHand().size() == 3 ){

                  return false;

                }
            }

            return true;
        }
        finally {
            gameLock.unlock();;
        }
    }

//    private void checkAndDiscardCard(PlayerData currentPlayer)
//    {
//        gameLock.lock();
//        try {
//            if(tableGame.getState()==TableGameStatus.FLOP){
//                if(!currentPlayer.isHasDiscardCard() && currentPlayer.getHand()!=null &&  currentPlayer.getHand().size() == 3 ){
//
//                    try {
//                        Card forDiscard = currentPlayer.getHand().get(2);
//                        currentPlayer.setDiscardedCard(forDiscard.toString());
//                    } catch (Exception ex){}
//                    currentPlayer.getHand().remove(currentPlayer.getHand().size() - 1);
//                    currentPlayer.setHasDiscardCard(true);
//
//                }
//            }
//        }
//        finally {
//        gameLock.unlock();;
//        }
//    }

    protected void runTurnTimer(){
        if(this.turnTimer==null){

            this.playerTurnStartTime = new Date().getTime();

            TimerTask task = new TimerTask() {
                public void run() {

                    gameLock.lock();
                    try {

                        turnTimer = null;
                        PlayerData currentPlayer = tableGame.getPlayers().get(tableGame.getCurrentActivePlayerIndex());
                        // checkAndDiscardCard(currentPlayer);
                        //ako nije izabrao kartu uradi mu flop
                        if (tableGame.getState() == TableGameStatus.FLOP && !currentPlayer.isHasDiscardCard() && currentPlayer.getHand().size() == 3) {

                            if (tableGame.getPlayers() != null && tableGame.getCurrentActivePlayerIndex() != null && tableGame.getPlayers().size() > tableGame.getCurrentActivePlayerIndex()) {
                                currentPlayer.defaultActionDone();
                                logger.debug("Igrac nije izabrao kartu: ideo u Fold");
                                currentPlayer.setRoundBetAmount(BigDecimal.ZERO);
                                currentPlayer.setAction(PlayerGameActionType.FOLD);
                                currentPlayer.setActionCount(currentPlayer.getActionCount() + 1);
                                currentPlayer.setActionAmount(BigDecimal.ZERO);
                                currentPlayer.setActionUuid(UUID.randomUUID().toString());

                                currentPlayer.setHasPlayed(true);
                                checkAndSetNext();
                            }


                        } else {
                            defaultTurnAction();

                        }

                    }
                    finally {
                        gameLock.unlock();
                    }

                }
            };
            this.turnTimer = new Timer("Timer");
            long delay = getPlayerActionTime();
            this.turnTimer.schedule(task, delay);
        }
    }
}

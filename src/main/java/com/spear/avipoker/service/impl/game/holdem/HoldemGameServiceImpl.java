package com.spear.avipoker.service.impl.game.holdem;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Game;
//import com.spear.avipoker.domain.Player;
import com.spear.avipoker.domain.enumeration.*;
//import com.spear.avipoker.domain.game.data.JackpotData;
import com.spear.avipoker.domain.game.data.PlayerData;
import com.spear.avipoker.domain.game.data.PotData;
import com.spear.avipoker.domain.game.data.WinnerData;
import com.spear.avipoker.service.dto.*;
import com.spear.avipoker.service.game.GameService;
import com.spear.avipoker.service.game.holdem.HandRanking;
//import com.spear.avipoker.service.game.holdem.HoldemGameService;
import com.spear.avipoker.service.impl.game.GameServiceImpl;
//import com.spear.avipoker.service.util.DateUtil;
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
public class HoldemGameServiceImpl extends GameServiceImpl implements GameService {

//    //@Autowired
//    protected  SimpMessagingTemplate template; //this is template for sending Stomp messages manually
//
//   //@Autowired
//    protected  UserRepository userRepository;

    public HoldemGameServiceImpl(CasinoTable casinoTable ) {
        super( casinoTable);
    }

    @Override
    protected boolean onBeforePlayerAction(PlayerGameActionType actionType, BigDecimal callAmountValue, BigDecimal roundBetAmount, UserActionDTO userActionDTO, PlayerData currentPlayer) {
        return true; //Pineapple ovo koristi
    }

    @Override
    public long getPlayerActionTime(){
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
       // this.jackpot = new JackpotData(getCasinoTable().getJackpotMin(),getCasinoTable().getJackpotMax());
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
        tableGame.setCasinoTable(this.getCasinoTable());
        tableGame.setId(null);
        tableGame.setUuid(UUID.randomUUID().toString());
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
        tableGame.setHandSize(2);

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


        //test za dva igraca
//        this.tableGame.getDeck().set(0,Card.ace_of_hearts);
//        this.tableGame.getDeck().set(2,Card.two_of_hearts);
//
//        //dve karte drugog igraca
//        this.tableGame.getDeck().set(1,Card.ten_of_spades);
//        this.tableGame.getDeck().set(3,Card.king_of_hearts);
//
//
//        //community karte
//        this.tableGame.getDeck().set(5,Card.five_of_hearts);
//        this.tableGame.getDeck().set(6,Card.jack_of_hearts);
//        this.tableGame.getDeck().set(7,Card.eight_of_diamonds);
//        this.tableGame.getDeck().set(9,Card.ace_of_spades);
//        this.tableGame.getDeck().set(11,Card.three_of_hearts);


//        //test za tri igraca
//        this.tableGame.getDeck().set(0,Card.ace_of_spades);
//        this.tableGame.getDeck().set(3,Card.ace_of_clubs);
//
//        //dve karte drugog igraca
//        this.tableGame.getDeck().set(1,Card.queen_of_diamonds);
//        this.tableGame.getDeck().set(4,Card.queen_of_hearts);
//
//        //dve karte za treceg igraca
//        this.tableGame.getDeck().set(2,Card.two_of_hearts);
//        this.tableGame.getDeck().set(5,Card.two_of_spades);
//
//
//        //community karte
//        this.tableGame.getDeck().set(7,Card.four_of_diamonds);
//        this.tableGame.getDeck().set(8,Card.five_of_hearts);
//        this.tableGame.getDeck().set(9,Card.jack_of_spades);
//        this.tableGame.getDeck().set(11,Card.six_of_hearts);
//        this.tableGame.getDeck().set(13,Card.eight_of_hearts);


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
                this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS,100);
                return;
            }else if(this.numOfPlayersThatCanPlay()<2){ // ako je neko uradio all in, idi na showdown
                if(this.tableGame.getState()==TableGameStatus.RIVER){
                    this.setStateAfterDelay(TableGameStatus.SHOWDOWN, 100); //ako je vec u river idi normalno
                }else {
                    this.setStateAfterDelay(TableGameStatus.ALL_IN_DIALOG,100); /// ako je stanje ranije od river, postavi svima pitanje hoce li double all in
                }

                return;
            }

            switch (this.tableGame.getState()){
                case PREFLOP:
                    this.foundFirstActivePlayer();
                    this.setStateAfterDelay(TableGameStatus.FLOP, 100);
                    break;
                case FLOP:
                    this.foundFirstActivePlayer();
                    this.setStateAfterDelay(TableGameStatus.TURN, 100);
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
            //igor
            if (currentPlayer.getAction() == PlayerGameActionType.FOLD || currentPlayer.getAction() == PlayerGameActionType.ALL_IN) {
                //ovaj vise ne moze da igra, vidi za sledece
                continue;
            }
            //proveri ovaj uslov dobro, ne radi kada igrac uradi fold
            if ((!(this.calculateCallAmount(currentPlayer).compareTo(BigDecimal.ZERO) ==0 ) || currentPlayer.getAction() == PlayerGameActionType.NOT_DEFINED
                    || !currentPlayer.isHasPlayed())) {

                isEnd = false;
                break;

            }
        }

        return isEnd;
    }

    protected void setState(TableGameStatus newState){
        String uuid = UUID.randomUUID().toString().substring(0,8);
        String stateTransition = tableGame.getState() + "->" + newState;

      //  logAdvanced("SET STATE " + uuid  +  " START " + stateTransition);

        gameLock.lock();
        try
        {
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

                    return;
                }
            switch (newState) {
                case WAITING_FOR_PLAYERS:

                    updateCasinoTableFromDatabase();
                    //updateCasinoTableLockAndEntryCode();

                    TableGameInternalDTO newTable = (TableGameInternalDTO) this.tableGame.clone();

                    newTable.resetForNew();
                    this.tableGame = newTable;

                    if (this.tableGame.getPlayers().size() + this.tableGame.getNewPlayers().size() > 1) {
                        this.setStateAfterDelay(TableGameStatus.START_GAME, 1000);//bilo je 100
                    }


                    break;
                case UNKNOWN:
                    try{
                        Optional<CasinoTable> oCasinoTableFormDB = casinoTableRepository.findById(this.getCasinoTable().getId());
                        logAdvanced("TABLE STATE UNKNOWN LOOP");
                        if (oCasinoTableFormDB.isPresent()) {
                            CasinoTable casinoTableFormDB = oCasinoTableFormDB.get();
                            if (casinoTableFormDB.getStatus() != CasinoTableStatus.ACTIVE) {
                                logAdvanced("STILL UNKNOWN");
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

                    //IGOR QUICK AND DIRTY!!!
                    if (this.tableGame.getPlayers().size()+this.tableGame.getNewPlayers().size()<2)
                    {
                        this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS,50);
                        logAdvanced("START GAME ALI NEMA DOVOLJNO IGRACA, IDEM U WAITING FOR PLAYERS");
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }

                    for (PlayerData player : this.tableGame.getPlayers()) { // ako su neki igrali, promadji dealera i obrisi im role
                        //igor fix, zaostalo iz end game, cistitmo dodatno objekte
                        player.setHasCards(false);

                    }
                    this.shuffleDeck();//promesaj deck


//                //za test
//                    //dve karte prvog igraca
//                    tableGame.getDeck().set(0,Card.ten_of_clubs);
//                    tableGame.getDeck().set(2,Card.four_of_diamonds);
//
//                //dve karte drugog igraca
//                    tableGame.getDeck().set(1,Card.three_of_clubs);
//                    tableGame.getDeck().set(3,Card.two_of_diamonds);
//
//
//                //community karte
//                    tableGame.getDeck().set(5,Card.five_of_diamonds);
//                    tableGame.getDeck().set(6,Card.four_of_clubs);
//                    tableGame.getDeck().set(7,Card.four_of_spades);
//                    tableGame.getDeck().set(9,Card.three_of_hearts);
//                    tableGame.getDeck().set(11,Card.ace_of_diamonds);


////                //test za tri igraca
//                tableGame.getDeck().set(0,Card.ace_of_spades);
//                tableGame.getDeck().set(3,Card.ten_of_hearts);
//
//                //dve karte drugog igraca
//                tableGame.getDeck().set(1,Card.ace_of_diamonds);
//                tableGame.getDeck().set(4,Card.ten_of_clubs);
//
//                //dve karte za treceg igraca
//                tableGame.getDeck().set(2,Card.ace_of_hearts);
//                tableGame.getDeck().set(5,Card.ten_of_spades);
//
//
//                //community karte
//                tableGame.getDeck().set(7,Card.ace_of_clubs);
//                tableGame.getDeck().set(8,Card.five_of_hearts);
//                tableGame.getDeck().set(9,Card.jack_of_spades);
//                tableGame.getDeck().set(11,Card.six_of_hearts);
//                tableGame.getDeck().set(13,Card.eight_of_hearts);


                    // TEST ZA 4 IGRACA
//                this.deck.set(0,Card.ace_of_spades);
//                this.deck.set(4,Card.ace_of_diamonds);
//
//                //dve karte drugog igraca
//                this.deck.set(1,Card.queen_of_diamonds);
//                this.deck.set(5,Card.queen_of_hearts);
//
//                this.deck.set(2,Card.ten_of_spades);
//                this.deck.set(6,Card.ten_of_diamonds);
//
//                this.deck.set(3,Card.seven_of_spades);
//                this.deck.set(7,Card.seven_of_clubs);
//
//
//                //community karte
//                this.deck.set(9,Card.ace_of_clubs);
//                this.deck.set(10,Card.ace_of_hearts);
//                this.deck.set(11,Card.queen_of_clubs);
//                this.deck.set(13,Card.queen_of_spades);
//                this.deck.set(15,Card.ten_of_hearts);

//                this.deck.set(0,Card.ace_of_spades);
//                this.deck.set(3,Card.ace_of_diamonds);
//
//                //dve karte drugog igraca
//                this.deck.set(1,Card.queen_of_diamonds);
//                this.deck.set(4,Card.queen_of_hearts);
//
//                this.deck.set(2,Card.ten_of_spades);
//                this.deck.set(5,Card.ten_of_diamonds);
//
//
//                //community karte
//                this.deck.set(7,Card.ace_of_clubs);
//                this.deck.set(8,Card.ace_of_hearts);
//                this.deck.set(9,Card.queen_of_clubs);
//                this.deck.set(11,Card.queen_of_spades);
//                this.deck.set(13,Card.ten_of_hearts);


                    this.addMessage(new ActionInternalDTO(this.tableGame.getState(), ""));
                    this.tableGameUuid = UUID.randomUUID().toString();
                    this.tableGame.setCommunityCards(new ArrayList<>());
                    this.tableGame.setSecondCommunityCards(new ArrayList<>());
                    this.setUpPlayerRoles();//pomeri Dealer Button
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

                    //this.signalPlayerForCards(); // signalira fornt da player pgleda svoje karte
                    //treba da javi da svaki igrac treba da baci poziv da dobije svoje karte

                    delay = 3000;
                    this.tableGame.setStateExpectedDuration(delay);
                    this.setStateAfterDelay(TableGameStatus.PREFLOP, delay);//promeni stanje na PREFLOP //TODO treba se izmeni da kad svi dobiju karte da promeni stanje
                    break;
                case PREFLOP:
                    if (this.tableGame.getCommunityCards().size() != 0) {
                        logger.error("invalid number of community cards");
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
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
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }
                    this.minRaiseValue = BigDecimal.valueOf( this.tableGame.getBigBlind());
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

                    this.foundFirstActivePlayer();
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
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }
                case RIVER:
                    if (this.tableGame.getCommunityCards().size() < 3 || this.tableGame.getCommunityCards().size() >= 5) {
                        logger.error("invalid number of community cards");
                        logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
                        return;
                    }
                    this.minRaiseValue = BigDecimal.valueOf( this.tableGame.getBigBlind());
                    this.preparePlayersForNewTurn();
                    this.tableGame.setDeckIndex(tableGame.getDeckIndex() + 1);
                    this.drawCommunityCard();
                    this.sendChatMessageForCommunityCards();
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    for (PotData potData : this.tableGame.getPots()) {
                        potData.setRoundValue(potData.getValue());
                        this.tableGame.setRoundPot(this.tableGame.getRoundPot().add(potData.getValue()));
                    }
                    this.foundFirstActivePlayer();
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

                    for(PlayerData playerData: this.tableGame.getPlayers()){
                        if(playerData.getAction()!=PlayerGameActionType.FOLD){
                            this.publishStateOnUserUuid(playerData.getUser().getUuid().toString(),PlayerSignalType.DOUBLE_DIALOG);
                        }
                    }

                //    this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, delay);
                    this.setStateAfterDelay(TableGameStatus.SHOWDOWN, delay);
                    break;
                case SHOWDOWN:
                    this.tableGame.setRoundPot(BigDecimal.ZERO);
                    this.tableGame.setCardsShown(true);
                    //kraj igre, inivelisi potove i limitiraj na kraju, vrati pare ako treba
                    //this.checkPots();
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
                    logger.debug("STANJE SHOWDOWN, PRELAZIM U SHOW_WINNERS ZA " + delay);
                    this.tableGame.setStateExpectedDuration(delay);
//                    for(PlayerData playerData: this.tableGame.getPlayers()){
//                        if(playerData.getAction()!=PlayerGameActionType.FOLD){
//                            this.publishStateOnUserUuid(playerData.getUser().getUuid().toString(),PlayerSignalType.DOUBLE_DIALOG);
//                        }
//                    }
                    this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, delay);

                    break;
                case SHOW_WINNERS:

                    //ako smo u ovo stanje dosli bez showdowna, odradi samo ovo!!!!
                    if (tableGame.getPotsLimitedAndCommissionCalculated()==false){
                        limitOrDestroyPotsAndCalculateCommission();
                    }

                    BigDecimal currentJackpotValue= this.getCasinoTable().getCurrentJackpot();
                    int nrWinners = this.showPlayersCardsAndShowWinners();

                    //prvo da prikazemo poslednju akciju a onda za svakog pobednika 5.4 sekunde za animaciju
                    delay = 2200 + nrWinners * 4600;
                    if(this.getCasinoTable().getCurrentJackpot().compareTo(BigDecimal.ZERO)==0 && !(this.getCasinoTable().getCurrentJackpot().compareTo(currentJackpotValue)==0)){
                        delay+=6000;
                    }
                    this.tableGame.setStateExpectedDuration(delay);

                    logger.debug("STANJE SHOW_WINNERS, PRELAZIM U END GAME ZA " + delay);
                    this.publishData(this.currentWinnerResult);
                    this.setStateAfterDelay(TableGameStatus.END_GAME, delay);//4000

                    //ovo iznad publishuje state, izadji odavde
                    logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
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
                   // logAdvanced("START SETTING currentWinnerResult to null SetState Holdem. line 551  ");
                    this.currentWinnerResult = null;
                   // logAdvanced("END SETTING currentWinnerResult to null SetState Holdem. line 553  ");
                    delay = 100;
                    this.tableGame.setStateExpectedDuration(delay);
                    this.setStateAfterDelay(TableGameStatus.WAITING_FOR_PLAYERS, delay);
                    break;

            }


            publishState();
            logAdvanced("SET STATE " + uuid  + " END " + stateTransition);
        }
        catch (Exception ex){
            logger.error("Error in set state: ", ex);

        }
        finally {
            gameLock.unlock();
        }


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

    protected void defaultTurnAction(){
        gameLock.lock();
        try {
            if (this.tableGame.getPlayers() != null && this.tableGame.getCurrentActivePlayerIndex() != null && this.tableGame.getPlayers().size() > this.tableGame.getCurrentActivePlayerIndex()) {
                PlayerData currentPlayer = this.tableGame.getPlayers().get(tableGame.getCurrentActivePlayerIndex());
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
                currentPlayer.defaultActionDone();
                this.checkAndSetNext();
            }
        }
        finally{
            gameLock.unlock();
        }

    }

    protected void preparePlayersForNewTurn(){
        for (PotData potData : this.tableGame.getPots()) {
            potData.setCurrentBet(BigDecimal.ZERO);
        }
        for (PlayerData currentPlayer : tableGame.getPlayers()) {
            if (currentPlayer.getAction() != PlayerGameActionType.FOLD && currentPlayer.getAction() != PlayerGameActionType.ALL_IN) {
                currentPlayer.setHasPlayed(false);
                currentPlayer.setAction(PlayerGameActionType.NOT_DEFINED );
                currentPlayer.setActionUuid(UUID.randomUUID().toString());
                currentPlayer.setActivePlayer(false);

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
            //kraj igre, iznivelisi potove, i uradi na kraju limit i vrati pare
            this.checkPots();
            publishState();
            this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS,100);
            return;
        }

        this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
        while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.FOLD || this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){
            if(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){
                this.checkPotValueForPlayer(this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()));

            }

            this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
        }
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);
        if(this.turnTimer==null){
            this.runTurnTimer();
        }else {
            this.turnTimer.cancel();
            this.turnTimer = null;
            this.runTurnTimer();
        }
        logger.debug("setnewActivePlayer YOU TURN SALJEM ZA STATE: " + tableGame.getState());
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

            System.out.println("--------------------------");
            System.out.println("pot value: " +winnerData.getPotValue());
            if(winnerData.getWinnersUuidWithHands().size()!=0){
                for(int i = 0; i<winnerData.getWinnersUuidWithHands().size(); i++){
                    UUID winnerUuid = winnerData.getWinnersUuidWithHands().get(i).getUuid();
                    System.out.println(i+ " winner uuid: " +winnerUuid.toString());

                    nrWinners ++;
                }

            }

            System.out.println("winner hand string: " + winnerData.getHandRanking().toString());
            System.out.println("hand rank: " + winnerData.getHandRanking().getRank());
            if(winnerData.getHandRanking().getHighCardsRanks().size()>0){
                System.out.println("hand card order: " + winnerData.getHandRanking().getHighCardsRanks().stream().map(Object::toString).collect(Collectors.joining(",")));
            }



            System.out.println("--------------------------");
            //AKO JE DZEKPOT PUN NE TREBA DA DODAJE, JACKPOT COMMISION KOJI OVDE DOLAZI TREBA DA BUDE 0, A KUCA DA DOBIJA TAJ PROCENAT
            this.addToJackpotValue(getCasinoTable(), potData.getJackpotCommission());
            //this.jackpot.addToValue(potData.getJackpotCommission());
        }

        PlayerData jackpotWinner = this.checkForJackpotWinner();
        if(jackpotWinner!=null){
            results.add(this.jackpotDataToResult(jackpotWinner, GameResultType.JACKPOT_WINNER));
            this.saveAndResetJackpot(jackpotWinner, tableGame.getWeekNr());
        }
        logAdvanced("START SETTING currentWinnerResult TO ZERO showPlayerCardsAndShowWinners Holdem. line 758  ");
        this.currentWinnerResult = results;
        logAdvanced("END SETTING currentWinnerResult TO ZERO showPlayerCardsAndShowWinners Holdem. line 760  ");
        return nrWinners;
    }

    protected WinnerData determineWinner(PotData potData, ArrayList<Card> communityCards, boolean secondCommunityCards){
        BigDecimal winnerValue = potData.getValue().subtract(potData.getCommission());
        if(potData.getPlayersUuid().size()==1){
            winnerValue = potData.getValue();
        }
        WinnerData winnerData = new WinnerData(winnerValue,secondCommunityCards);
        List<WinnerUuidWithHandDTO> winnersUuidWithHand = new ArrayList<>();
        HandRanking highestRanking = null;
        int numOfActiveInPot = 0;
        System.out.println("--------------------------");
        System.out.println("pot value: " +potData.getValue());
        if(communityCards.size()>0){
            System.out.println("community cards: " + communityCards.stream().map(Object::toString).collect(Collectors.joining(",")));
        }
        for (int i = 0; i<potData.getPlayersUuid().size();i++){
            for (PlayerData playerData : this.tableGame.getPlayers()) {

                if (playerData.getUser().getUuid().equals(potData.getPlayersUuid().get(i)) && playerData.getAction() != PlayerGameActionType.FOLD) {
                    numOfActiveInPot++;
                    System.out.println("-------*****************------");
                    System.out.println("player in pot: " +playerData.getUser().getLogin() + " with UUID: " + playerData.getUser().getUuid());
                    System.out.println("player cards: " + playerData.getHand().stream().map(Object::toString).collect(Collectors.joining(",")));
                    ArrayList<Card> cards = new ArrayList<>();
                    cards.addAll(playerData.getHand());

                    cards.addAll(communityCards);

                    HandRanking hr = HandRanking.evaluate(cards);

                    //igor promena bilo je >=0
                    if (highestRanking == null || hr.compareTo(highestRanking) > 0) {
                        winnersUuidWithHand = new ArrayList<>();
                        winnersUuidWithHand.add(new WinnerUuidWithHandDTO(playerData.getUser().getUuid(),hr));
                        highestRanking = hr;
                    } else if (hr.compareTo(highestRanking) == 0) {//2 ili vise pobednika
                        highestRanking = hr;
                        winnersUuidWithHand.add(new WinnerUuidWithHandDTO(playerData.getUser().getUuid(),hr));
                    }
                    if(winnerData!=null){
                        if(winnersUuidWithHand.size()!=0){
                            System.out.println("current winners uuid: " + winnersUuidWithHand.toString());
                        }
                        if(highestRanking!=null){
                            System.out.println("current winner hand string: " + highestRanking.toString());
                            System.out.println("current hand rank: " + highestRanking.getRank());
                            if(highestRanking.getHighCardsRanks().size()>0){
                                System.out.println("current hand card order: " +highestRanking.getHighCardsRanks().stream().map(Object::toString).collect(Collectors.joining(",")));
                            }
                        }


                    }

                    System.out.println("-------*****************------");
                }

            }
        }
        winnerData.setHandRanking(highestRanking);
        winnerData.setWinnersUuidWithHands(winnersUuidWithHand);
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
                    if(winnerData.getHandRanking()==null ||  winnerData.getHandRanking().getRank() == Ranking.AUTO_WIN){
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
                        //message = player.getUser().getNickname() + " won a pot of " + winAmount +  " with " + winnerData.getHandRanking().toString();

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


    protected void runTurnTimer(){

        gameLock.lock();
        try {
            if (this.turnTimer == null) {

                this.playerTurnStartTime = new Date().getTime();

                TimerTask task = new TimerTask() {
                    public void run() {
                        turnTimer = null;
                        defaultTurnAction();
                        System.out.println("Player turn timer run out, performing default action ");
                    }
                };
                this.turnTimer = new Timer("Timer");

                long delay = getPlayerActionTime();
                this.turnTimer.schedule(task, delay);
            }
        }
        finally {
            gameLock.unlock();
        }

    }

    @Override
    protected int numOfPlayersThatCanPlayOrDiscard() {
        return numOfPlayersThatCanPlay();
    }

}

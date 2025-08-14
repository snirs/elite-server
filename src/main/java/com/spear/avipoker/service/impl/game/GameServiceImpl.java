package com.spear.avipoker.service.impl.game;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spear.avipoker.domain.*;
import com.spear.avipoker.domain.enumeration.*;
import com.spear.avipoker.domain.game.data.*;
import com.spear.avipoker.repository.*;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.UserBalanceService;
import com.spear.avipoker.service.dto.ChatMessageDTO;
import com.spear.avipoker.service.UserTableSessionService;
import com.spear.avipoker.service.dto.*;
import com.spear.avipoker.service.game.GameService;
import com.spear.avipoker.service.mapper.PlayerActionMapper;
import com.spear.avipoker.service.mapper.TableGameMapper;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.errors.InternalServerErrorException;
import com.spear.avipoker.web.rest.util.JsonConverterUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public abstract class GameServiceImpl implements GameService {

    protected static final Logger logger = LoggerFactory.getLogger(GameServiceImpl.class);

    protected final int DEFAULT_TIME_FOR_PLAYER_MOVE = 30000;

    protected final int TIMEOUT_TIME = 120000;

    protected final int MIN_PLAYER_TIME_FOR_JACKPOT = 2000;//20000

    protected ReentrantLock gameLock = new ReentrantLock();

    @Autowired
    private SimpMessagingTemplate template; //this is template for sending Stomp messages manually

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TableGameRepository tableGameRepository;

    @Autowired
    private JackpotHistoryRepository jackpotHistoryRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PlayerActionRepository playerActionRepository;

    @Autowired
    protected CasinoTableRepository casinoTableRepository;

    @Autowired
    private UserBalanceService userBalanceService;

    @Autowired
    private UserTableSessionService userTableSessionService;

    private final CasinoTable casinoTable;

    protected  TableGameInternalDTO tableGame;

    private List<ReserveSeat> reserveSeats = new ArrayList<>();
    private List<BuyChipsRequest> requestsToAddChips = new ArrayList<>();
    protected List<Integer> emptySeats = new ArrayList<>();
    protected Timer turnTimer = null;
    private Timer stateTimer = null;

    protected long playerTurnStartTime = 0;
    protected BigDecimal minRaiseValue = BigDecimal.ZERO;//  tableGame.getBigBlind().longValue();
    private String gameTableChannel;

    protected String tableGameUuid;
    protected List<GameResultDTO> currentWinnerResult;

   // protected JackpotData jackpot;

    @Override
    public TableGameInternalDTO getTableGame(){
        return this.tableGame;
    }

    protected GameServiceImpl(CasinoTable casinoTable) {
        this.casinoTable = casinoTable;
    }

    @Override
    public void setChannelName(String channelName){
        this.gameTableChannel = channelName;
    }

    @Override
    public void setTableType(String type){
        this.tableGame.setTableType(type);
    }

    @Override
    public void setSmallAndBigBlind(int smallBlind, int bigBlind){
        this.tableGame.setBigBlind(bigBlind);
        this.tableGame.setSmallBlind(smallBlind);
        this.minRaiseValue = BigDecimal.valueOf(bigBlind);

    }

    @Override
    public void setNumOfSeats(int numOfSeats){
        this.tableGame.setNumOfSeats(numOfSeats);
        this.emptySeats = new ArrayList<>();
        for (int i = 0; i<this.tableGame.getNumOfSeats(); i++){ //number of seats for a table
            this.emptySeats.add(i);
        }
        casinoTable.setNrActivePlayers(tableGame.getNumOfSeats()-emptySeats.size());
    }


    @Override
    public CasinoTable getCasinoTable() {
        return casinoTable;
    }

    //vraca aktivne, nove i no funds
    @Override
    public List<PlayerDTO> getActivePlayers(){
        gameLock.lock();
        try {
            List<PlayerDTO> result = new ArrayList<>();
            for (PlayerData player : this.tableGame.getPlayers()) {
                result.add(new PlayerDTO(player, true));
            }
            for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
                result.add(new PlayerDTO(newPlayer, true));
            }
            for (PlayerData noFundPlayer : this.tableGame.getNoFundsPlayers()) {
                result.add(new PlayerDTO(noFundPlayer, true));
            }
            return result;
        }
        finally {
            gameLock.unlock();
        }

    }


    @Override
    public String resetCasinoTable(){
        this.tableGame.setPlayers(new ArrayList<>());
        this.tableGame.setPots(new ArrayList<>());
        PotData mainPot = new PotData();
        this.tableGame.getPots().add(mainPot);
        this.tableGame.setRoundPot(BigDecimal.ZERO);
        this.tableGame.setCommunityCards(new ArrayList<>());
        this.tableGame.setSecondCommunityCards(new ArrayList<>());
        this.tableGame.setNewPlayers(new ArrayList<>());
        this.tableGame.setPlayersToLeave(new ArrayList<>());
        this.tableGame.setNoFundsPlayers(new ArrayList<>());
        this.tableGame.setCurrentActivePlayerIndex(null);
        this.tableGame.setStateCounter(0);
        this.tableGame.setLastDealerSeatNum(null);
        this.tableGame.setPublicActions(new ArrayList<>());
        this.tableGame.setAllPlayersActions(new ArrayList<>());
        this.tableGame.setDeck(new ArrayList<>());
        this.createDeck();
        this.tableGame.setDeckIndex(0);
        this.emptySeats = new ArrayList<>();
        for (int i = 0; i<this.tableGame.getNumOfSeats(); i++){ //number of seats for a table
            this.emptySeats.add(i);
        }
        this.reserveSeats = new ArrayList<>();
        if (this.turnTimer!=null){
            this.turnTimer.cancel();
        }

        casinoTable.setNrActivePlayers(tableGame.getNumOfSeats()-emptySeats.size());

        this.turnTimer = null;
        this.setState(TableGameStatus.WAITING_FOR_PLAYERS);
        return "reset ok";
    }

    @Override
    public TableGameActionResultDTO reserveSeat(JoinGameRequestDTO data){
        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {
                throw new BadRequestException("Unknown user");
            }

            User newUser = oUser.get();

            for (PlayerData playerData : this.tableGame.getPlayers()) {
                if (newUser.getUuid().equals(playerData.getUser().getUuid())) {
                    throw new BadRequestException("User is already in the game"); //Greska: taj player vec igra
                }
            }

            for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
                if (newUser.getUuid().equals(newPlayer.getUser().getUuid())) {
                    throw new BadRequestException("User is already in the game"); //Greska: taj player je vec za stolom
                }
            }

            for (PlayerData playerLeft : this.tableGame.getPlayersToLeave()) {
                if (newUser.getUuid().equals(playerLeft.getUser().getUuid())) {
                    throw new BadRequestException("User has left the game"); //Greska: ovaj igrac je upravo izasao sa stola ( dogovor sa Igorom )
                }
            }

            BigDecimal userBalance = userBalanceService.getUserBalance(newUser, DateUtil.getCurrentIsraeliWeekNr());
            if (userBalance.compareTo(BigDecimal.valueOf(casinoTable.getMinBuyIn())) < 0){
                throw new BadRequestException("Not enough funds");
            }

            this.checkTimeoutPlayers();

            if (data == null) {
                if (this.emptySeats.size() > 0) {
                    int empty = this.emptySeats.get(0);
                    data = new JoinGameRequestDTO(empty);
                } else {
                    return null;//Greska: Sve je zauzeto
                }
            }

            boolean isTaken = true;


            Iterator<Integer> iteratorEmpty = this.emptySeats.iterator();
            while (iteratorEmpty.hasNext()) {
                Integer current = iteratorEmpty.next();
                if (current == data.getSeatNum()) {
                    iteratorEmpty.remove();
                    this.reserveSeats.add(new ReserveSeat(data.getSeatNum(), newUser));
                    isTaken = false;
                    break;
                }

            }


            if (isTaken) {
                return null; // Greska: Zauzeto mesto
            }

            casinoTable.setNrActivePlayers(tableGame.getNumOfSeats() - emptySeats.size());

          //  TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.tableGameUuid, casinoTable.getActionUuid(), casinoTable.getName(),  this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
            //        this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.casinoTable.getCurrentJackpot() );

            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

            List<GameResultDTO> results = this.generateGameStateData();
            results.add(new GameResultDTO(GameResultType.GAME_STATE_COUNTER, this.tableGame.getStateCounter().toString()));
            tableGameActionResultDTO.setGameResults(results);

            publishState();

            return tableGameActionResultDTO;
        }
        finally {
            gameLock.unlock();
        }
    }


    @Override
    public TableGameActionResultDTO joinGame(JoinGameRequestDTO data) throws BadRequestException {

        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {
                throw new BadRequestException("Unknown user!");
            }

            User newUser = oUser.get();
            logAdvanced("JOIN GAME USER " + newUser.getLogin());

            for (PlayerData playerData : this.tableGame.getPlayers()) {
                if (newUser.getUuid().equals(playerData.getUser().getUuid())) {
                    throw new BadRequestException("Player is already in the game!"); //Greska: taj player vec igra
                }
            }

            for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
                if (newUser.getUuid().equals(newPlayer.getUser().getUuid())) {
                    throw new BadRequestException("Player is already in the game!"); //Greska: taj player je vec za stolom
                }
            }

            for (PlayerData playerLeft : this.tableGame.getPlayersToLeave()) {
                if (newUser.getUuid().equals(playerLeft.getUser().getUuid())) {
                    throw new BadRequestException("Player has just left the table!"); //Greska: ovaj igrac je upravo izasao sa stola ( dogovor sa Igorom )
                }
            }

            this.checkTimeoutPlayers();

            if (data == null) {
                throw new BadRequestException("Wrong request"); //Greska: Sve je zauzeto
            }

            BigDecimal userBalanceOutsideTable = userBalanceService.getUserBalance(newUser, DateUtil.getCurrentIsraeliWeekNr());
            if (userBalanceOutsideTable.compareTo(data.buyIn) < 0 ){
                throw new BadRequestException("Not enough funds");
            }
            BigDecimal remainingOnTable = userTableSessionService.getMinBuyInValueForReturningUser(newUser, this.casinoTable);


            //1 nema para
            if (userBalanceOutsideTable.compareTo(BigDecimal.ZERO) == 0)
            {
                throw new BadRequestException("User has no funds");
            }

            //2 -mora da vrati pare na sto, ali nema dovoljno para. prikazi returning panel ali zabrani click
            else if(remainingOnTable.compareTo(BigDecimal.ZERO) > 0 && userBalanceOutsideTable.compareTo(remainingOnTable) < 0)
            {
                throw new BadRequestException("Not enough funds to continue session");
            }
            //3-mora da vrati pare na sto, i ima para. prikazi returning panel

            //3a ako je remaining on table vece od max buy ina onda mora tacnu vrednost
            else if (remainingOnTable.compareTo(BigDecimal.ZERO) > 0 && remainingOnTable.compareTo(BigDecimal.valueOf(this.casinoTable.getMaxBuyIn()))>=0 &&  userBalanceOutsideTable.compareTo(remainingOnTable) >= 0)
            {
               if (!(data.buyIn.compareTo(remainingOnTable) == 0)){
                   throw new BadRequestException("Invalid buy-in value");
               }
            }
            //3b mora da vrati pare na sto ali je tav rednost manja od max table buy ina, onda ima range izmedju
            else if (remainingOnTable.compareTo(BigDecimal.ZERO) > 0 && remainingOnTable.compareTo(BigDecimal.valueOf(this.casinoTable.getMaxBuyIn()))<0 &&  userBalanceOutsideTable.compareTo(remainingOnTable) >= 0)
            {
                if ( data.buyIn.compareTo(remainingOnTable) <0 || data.buyIn.compareTo(BigDecimal.valueOf(this.casinoTable.getMaxBuyIn()))>0 ){
                    throw new BadRequestException("Invalid buy-in value");
                }
            }

            //slucajevi kad se ne vraca na sto, vec se gleda njegov balans u odnosu na min i max vrednosti stola
            //4-ima nesto para, ali manje od minimuma, klijenti su rekli ne moze!!!!
            else if (remainingOnTable.compareTo(BigDecimal.ZERO) == 0 && userBalanceOutsideTable.compareTo(BigDecimal.valueOf(this.casinoTable.getMinBuyIn()))  <0   )
            {
                throw new BadRequestException("Not enough funds");
            }
            //5-ima vise od maksimuma ali manje od minimuma ogranici gornju vrednost slidera
            else if (remainingOnTable.compareTo(BigDecimal.ZERO) == 0 && userBalanceOutsideTable.compareTo(BigDecimal.valueOf(this.casinoTable.getMinBuyIn())) >=0 && userBalanceOutsideTable.compareTo(BigDecimal.valueOf(this.casinoTable.getMaxBuyIn()))    <0  )
            {
                if (data.buyIn.compareTo(BigDecimal.valueOf(this.casinoTable.getMinBuyIn())) <0 || data.buyIn.compareTo(userBalanceOutsideTable) > 0) {
                    throw new BadRequestException("Invalid buy-in value");
                }
            }
            else {
                if (data.buyIn.compareTo(BigDecimal.valueOf(this.casinoTable.getMinBuyIn())) <0 || data.buyIn.compareTo(BigDecimal.valueOf(this.casinoTable.getMaxBuyIn()))  >0) {
                    throw new BadRequestException("Invalid buy-in value");
                }
            }


            boolean isTaken = true;

            Iterator<Integer> iteratorEmpty = this.emptySeats.iterator();
            while (iteratorEmpty.hasNext()) {
                Integer current = iteratorEmpty.next();
                if (current == data.getSeatNum()) {
                    iteratorEmpty.remove();
                    isTaken = false;
                    break;
                }

            }
            if (isTaken) {
                Iterator<ReserveSeat> iteratorSeats = this.reserveSeats.iterator();
                while (iteratorSeats.hasNext()) {
                    ReserveSeat currentSeat = iteratorSeats.next();
                    if (currentSeat.getSeatNum() == data.getSeatNum() && currentSeat.getUser().getUuid().equals(newUser.getUuid())) {
                        iteratorSeats.remove();
                        isTaken = false;
                        break;
                    }

                }
                if (isTaken) {
                    throw new BadRequestException("This seat is already taken!");// Greska: Zauzeto mesto
                }

            }


            UserTableSession userTableSession = userTableSessionService.startNewUserTableSession(newUser, this.casinoTable, data.getBuyIn(), "Join game");
            PlayerData player = new PlayerData(data.getSeatNum(), new UserData(newUser,  userTableSession));

            if (tableGame.getState() == TableGameStatus.WAITING_FOR_PLAYERS) {
                player.setType(PlayerType.ACTIVE);
                this.tableGame.getPlayers().add(player);
                Collections.sort(this.tableGame.getPlayers());

                //IGOR VRATI OVO NA > 1
                if (this.tableGame.getPlayers().size()+ this.tableGame.getNewPlayers().size() > 1) {//(players.size()>1){
                    this.setStateAfterDelay(TableGameStatus.START_GAME, 1000);

                }

            } else {
                player.setType(PlayerType.NEW);
                this.tableGame.getNewPlayers().add(player);
            }

            casinoTable.setNrActivePlayers(tableGame.getNumOfSeats() - emptySeats.size());

//            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.tableGameUuid, this.tableGame.getSmallBlind(),
//                    this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.jackpot.getCurrentValue());
          //  TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.tableGameUuid, casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
            //        this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.getCasinoTable().getCurrentJackpot());


            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

            List<GameResultDTO> results = this.generateGameStateData();
            results.add(new GameResultDTO(GameResultType.GAME_STATE_COUNTER, this.tableGame.getStateCounter().toString()));
//            JsonConverterUtil jsonConverter = new JsonConverterUtil();
//            String chatJson =  jsonConverter.convertObjectToJson(this.tableGame.getPublicActions());
//            results.add(new GameResultDTO(GameResultType.GAME_CHAT_JSON, chatJson)); // za testiranje ... prebacio sam u on join table
            tableGameActionResultDTO.setGameResults(results);

            String message = "<user>"+player.getUser().getNickname()+ "</user>" + " has joined the table";
            this.addMessage(new ActionInternalDTO(player, this.tableGame.getState(), MessageType.SYSTEM_MESSAGE, message));
            this.publishStateOnUserUuid(player.getUser().getUuid().toString(),PlayerSignalType.YOU_JOINED);

            publishState();
            logAdvanced("JOIN GAME END ");
            return tableGameActionResultDTO;
        }
        finally {
            gameLock.unlock();
        }

    }

    @Override
    public TableGameActionResultDTO payToPlayNext(){

        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {// || (this.gameState!=TableGameStatus.START_GAME && this.gameState!=TableGameStatus.PREFLOP )){
                return null;
            }

            User user = oUser.get();

            for (PlayerData player : this.tableGame.getNewPlayers()) {
                if (player.getUser().getUuid().equals(user.getUuid())) {
                    player.setHasPaidToPlayNext(true);
                    break;
                }

            }
//
//            TableGameActionResultDTO result = new TableGameActionResultDTO(this.tableGameUuid, this.tableGame.getSmallBlind(),
//                    this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.jackpot.getCurrentValue());

           // TableGameActionResultDTO result = new TableGameActionResultDTO(this.tableGameUuid, casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
             //       this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.getCasinoTable().getCurrentJackpot());

            TableGameActionResultDTO result = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

            return result;
        }
        finally {
            gameLock.unlock();
        }
    }

    @Override
    public TableGameActionResultDTO getPlayerCards(){

        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {// || (this.gameState!=TableGameStatus.START_GAME && this.gameState!=TableGameStatus.PREFLOP )){
                return null;
            }


            User user = oUser.get();

            logger.debug("CALL TO GET PLAYERS CARDS, STATE: " + this.tableGame.getState());

            boolean foundPlayer = false;
            PlayerData current = null;
            for (PlayerData player : this.tableGame.getPlayers()) {
                current = player;
                if (current.getUser().getUuid().equals(user.getUuid())) {
                    foundPlayer = true;
                    break;
                }

            }
            List<GameResultDTO> cards = new ArrayList<>();

            if (foundPlayer == false){
                //ovo novi igrac trazi karte ili onaj bez para, nema karata za njega
                return  getCurrentTableGameState(); //
            }

            try {
                String resultCards = "";

                for (int i = 0; i < current.getHand().size(); i++) {
                    assert current != null;
                    cards.add(cardToResult(current.getHand().get(i), GameResultType.PLAYER_CARD));
                    resultCards += current.getHand().get(i).toString() + ",";
                }
                logger.debug("Poziv get my cards for, hand size: " + current.getHand().size() + ", cards: " + resultCards);
            } catch (Exception ex) {
                logger.error("get my cards error: ");
                throw ex;
            }

            if (current != null) {
                current.setHasCards(true);
            }


            //IGOR
            TableGameActionResultDTO result = getCurrentTableGameState();
            result.getGameResults().addAll(cards);

            //KRAJ IGOR

            this.playerCheckForCards();

            return result;
        }
        finally {
            gameLock.unlock();
        }

    }

    @Override
    public TableGameActionResultDTO discardCard(CardDiscardedDTO discardedDTO){

        gameLock.lock();
        try
        {
            logger.debug("STIGAO ZAHTEV DA SE ODBACI KARTA: " + discardedDTO.getCardId());
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {// || (this.gameState!=TableGameStatus.START_GAME && this.gameState!=TableGameStatus.PREFLOP )){
                return null;
            }

            User user = oUser.get();

            PlayerData current = null;
            for (PlayerData player : this.tableGame.getPlayers()) {
                 current = player;
                if (current.getUser().getUuid().equals(user.getUuid())) {
                    break;
                }

            }


            if (current.getHand() == null || current.getHand().size()!=3){
                logger.error("Discard card za igraca koji nema 3 karte. user: " + current.getUser().getLogin() + ", hand size: " + (current.getHand() == null ? 0 : current.getHand().size() ));
                return null;
            }


            Integer index = null;
            for (int i = 0; i < current.getHand().size(); i++) {
                assert current != null;
                if (current.getHand().get(i).getId() == discardedDTO.getCardId()) {
                    index = i;
                    break;
                }
            }

            String discardedCardString = null;
            //logger.debug("INDEX KARTE KOJE TREBA IZBACITI IGRACA JE: " + index);
            if (index != null) {
                discardedCardString = current.getHand().get(index.intValue()).toString();
                current.getHand().remove(index.intValue());
            } else {
                return null;//on nema tu kartu
            }

            List<GameResultDTO> gameResults = new ArrayList<>();

            // logger.debug("NOVA VELICINA LISTE: " + current.getHand().size());
            try {
                for (int i = 0; i < current.getHand().size(); i++) {
                    assert current != null;
                    gameResults.add(cardToResult(current.getHand().get(i), GameResultType.PLAYER_CARD));
                }

            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
                throw ex;
            }

            if (current != null) {

                current.setHasDiscardCard(true);
                current.setDiscardedCard(discardedCardString);

                if(current.getAction()==PlayerGameActionType.ALL_IN) {
                   checkPotValueForPlayer(current);
                }

                String message = "<user>"+ current.getUser().getNickname()+"</user>" + " discards card " + discardedCardString;
                this.addMessage(new ActionInternalDTO(current,this.tableGame.getState(),MessageType.SYSTEM_MESSAGE,message,false));


                if(current.getAction()==PlayerGameActionType.ALL_IN || this.numOfPlayersThatCanPlay()<2){
                    if (this.turnTimer != null) {
                        this.turnTimer.cancel();
                        this.turnTimer = null;
                    }
                    current.setLastActionTime(new Date().getTime());
                    if(current.getAction()==PlayerGameActionType.NOT_DEFINED){
                        current.setAction(PlayerGameActionType.CHECK);
                        current.setActionUuid(UUID.randomUUID().toString());//igor dodao
                    }
                    current.setHasPlayed(true);
                    this.checkAndSetNext();
                }
            }

            this.publishStateOnUserUuid(current.getUser().getUuid().toString(),PlayerSignalType.NEW_CARDS);
           // TableGameActionResultDTO result = new TableGameActionResultDTO(this.tableGameUuid, casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
             //       this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.casinoTable.getCurrentJackpot());

            TableGameActionResultDTO result = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

            //dodaj jos pat informacjza za klijenta
            gameResults.add(new GameResultDTO(GameResultType.GAME_STATE, tableGame.getState().toString()));

            for (PlayerData player : this.tableGame.getPlayers()) {
                gameResults.add(playerToResult(player, GameResultType.PLAYER_DATA));

            }

            //result.setId(gameSession.getId());
            result.setTime(new Date());
            result.setGameResults(gameResults);
            return result;
        }
        finally {
            gameLock.unlock();
        }

    }

    protected void logAdvanced(String message){

        String tableId = this.getCasinoTable().getId().toString();
        String gameUuid = "";
        if (tableGame!=null && tableGame.getUuid()!=null && tableGame.getUuid().length()>10) gameUuid = tableGame.getUuid().substring(0,8);

        logger.debug("tid:" + tableId + ", guid: " + gameUuid + ", msg: " + message);
    }

    @Override
    public TableGameActionResultDTO leaveGame() {
        logAdvanced("LEAVE GAME START");
        gameLock.lock();
        try {
            logAdvanced("LEAVE GAME, INSIDE LOCK, TRENUTNO STANJE JE: " + tableGame.getState());
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());
            if (!oUser.isPresent()) {
                return null;
            }
            User userToLeave = oUser.get();

            PlayerData playerToLeave = null;
            int index = -1;

            for (int i = 0; i < this.tableGame.getPlayers().size(); i++) {
                PlayerData current = this.tableGame.getPlayers().get(i);
                if (current.getUser().getUuid().equals(userToLeave.getUuid())) {
                    index = i;
                    playerToLeave = this.tableGame.getPlayers().get(index);
                    break;
                }

            }

            //System.out.println("state timer: " + this.stateTimer);

            if (playerToLeave != null && index > -1) {

                if (this.tableGame.getState() != TableGameStatus.WAITING_FOR_PLAYERS && this.tableGame.getState() != TableGameStatus.END_GAME ) {
                    playerToLeave.setType(PlayerType.LEFT);
                    this.tableGame.getPlayersToLeave().add(playerToLeave);
                }


                Integer nextActivePlayerSeatNum = null;


                if (this.tableGame.getState() != TableGameStatus.END_GAME && this.tableGame.getState() != TableGameStatus.WAITING_FOR_PLAYERS && this.tableGame.getState() != TableGameStatus.SHOW_WINNERS && this.tableGame.getState() != TableGameStatus.SHOWDOWN) {

                    if (playerToLeave.isActivePlayer()) {
                        if (this.turnTimer != null) {
                            this.turnTimer.cancel();
                            this.turnTimer = null;
                        }
                        playerToLeave.setRoundBetAmount(BigDecimal.ZERO);
                        playerToLeave.setRole(PlayerGameRole.PLAYER_LEFT);
                        playerToLeave.setAction(PlayerGameActionType.FOLD);
                        playerToLeave.setActionUuid(UUID.randomUUID().toString());
                        playerToLeave.setHasPlayed(true);
                        this.checkAndSetNext();

                    } else {
                        playerToLeave.setRole(PlayerGameRole.PLAYER_LEFT);
                        playerToLeave.setAction(PlayerGameActionType.FOLD);
                        playerToLeave.setActionUuid(UUID.randomUUID().toString());
                        playerToLeave.setHasPlayed(true);

                        if (this.numOfPlayersInGame() < 2) {
                            cancelStateTimerIfNotNull();
                            this.setStateAfterDelay(TableGameStatus.SHOW_WINNERS, 100);
                        }

                    }
                    if (this.tableGame.getCurrentActivePlayerIndex() != null && this.tableGame.getPlayers() != null && this.tableGame.getPlayers().size() > this.tableGame.getCurrentActivePlayerIndex()) {
                        nextActivePlayerSeatNum = this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getSeatNumber();
                    }
                }

                if (this.tableGame.getState() != TableGameStatus.SHOW_WINNERS && this.tableGame.getState() != TableGameStatus.SHOWDOWN) {
                    this.tableGame.getPlayers().remove(index);
                }


                if (nextActivePlayerSeatNum != null) {
                    for (int i = 0; i < this.tableGame.getPlayers().size(); i++) {
                        if (this.tableGame.getPlayers().get(i).getSeatNumber() == nextActivePlayerSeatNum) {
                            this.tableGame.setCurrentActivePlayerIndex(i);
                            break;
                        }
                    }

                }

            } else {
                for (int i = 0; i < this.tableGame.getNewPlayers().size(); i++) {
                    PlayerData current = this.tableGame.getNewPlayers().get(i);
                    if (current.getUser().getUuid().equals(userToLeave.getUuid())) {
                        playerToLeave = this.tableGame.getNewPlayers().get(i);
                        index = i;
                        break;
                    }
                }

                if (index > -1) {
                    this.tableGame.getNewPlayers().remove(index);
                }
                else {
                    for (int i = 0; i < this.tableGame.getNoFundsPlayers().size(); i++) {
                        PlayerData current = this.tableGame.getNoFundsPlayers().get(i);
                        if (current.getUser().getUuid().equals(userToLeave.getUuid())) {
                            playerToLeave = this.tableGame.getNoFundsPlayers().get(i);
                            index = i;
                            break;
                        }
                    }
                    if (index > -1) {
                        this.tableGame.getNoFundsPlayers().remove(index);
                    }
                }
            }

            if (this.tableGame.getPlayers().size() + this.tableGame.getNewPlayers().size() == 0) {

                this.tableGame.setPlayersToLeave(new ArrayList<>());
            }
            this.checkAndFixAllSeats();

            closePlayerTableSession(playerToLeave, "Leave game");

            List<GameResultDTO> results = this.generateGameStateData();
            publishData(results);
            if(playerToLeave!=null){
                String message = "<user>"+playerToLeave.getUser().getNickname()+"</user>"+ " has left the table";
                this.addMessage(new ActionInternalDTO(playerToLeave, this.tableGame.getState(), MessageType.SYSTEM_MESSAGE, message));
                this.publishStateOnUserUuid(playerToLeave.getUser().getUuid().toString(),PlayerSignalType.YOU_LEFT);

            }


          //  TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.tableGameUuid, casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
            //        this.tableGame.getBigBlind(), this.tableGame.getTableType(), this.casinoTable.getCurrentJackpot());


            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

            tableGameActionResultDTO.setGameResults(results);

            logAdvanced("LEAVE GAME, BEFORE EXITING LOCK, TRENUTNO STANJE JE: " + tableGame.getState());

            return tableGameActionResultDTO;
        }
        finally {
            gameLock.unlock();
        }
    }

    protected void cancelStateTimerIfNotNull()
    {
        if (stateTimer!=null){
            stateTimer.cancel();
            stateTimer = null;
        }
    }
    public void closePlayerTableSession(PlayerData playerData, String message){

        try {

        if (playerData!=null && playerData.getUser()!=null && playerData.getUser().getUserTableSession()!=null ){
            UserTableSession userTableSession = playerData.getUser().getUserTableSession();
            if (userTableSession.getEndTime()==null) {
                userTableSessionService.closeActiveSession(userTableSession, message);
            }
        }
        }
        catch (Exception ex)
        {
            logger.error("COULD NOT CLOSE SESSION: " + ex.getMessage(), ex);
        }
    }

    @Override
    public TableGameActionResultDTO playerAction(UserActionDTO userActionDTO){

        gameLock.lock();
        try {

            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());
            if (!oUser.isPresent() || !(this.tableGame.getState() == TableGameStatus.PREFLOP || this.tableGame.getState() == TableGameStatus.FLOP || this.tableGame.getState() == TableGameStatus.TURN || this.tableGame.getState() == TableGameStatus.RIVER)) {
                return null;
            }
            User user = oUser.get();

            logAdvanced("USER " + user.getLogin() + " ACTION START " + userActionDTO.getCurrentRoundAction() + ", AMOUNT: " + userActionDTO.getBetAmount());

            PlayerData currentPlayer = null;
            if (this.tableGame.getPlayers().size() != 0) {
                currentPlayer = this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex());
            }

            if (currentPlayer == null || !currentPlayer.getUser().getUuid().equals(user.getUuid())) {
                return null;//Nije aktivan user , mozda treba da se napravi bolje error
            }

            //ako je vec uradio fold ne moze da igra
            if (currentPlayer.getAction() == PlayerGameActionType.FOLD){
                logger.error("Player " + currentPlayer.getUser().getNickname() + " is trying to perform action after fold");
                return null;
            }

            //ako su stigla dva poziva u kratkom razmaku <200ms, odbaci drugi
            if (currentPlayer.isHasPlayed() && currentPlayer.getLastActionTime()>0) {
                long currentDate = new Date().getTime();
                if (currentDate - currentPlayer.getLastActionTime() < 200) {
                    return null;
                }
            }

            //za igraca
            BigDecimal callAmountValueForPlayer = this.calculateCallAmount(currentPlayer);

            //trenutni bet na stolu
            BigDecimal callAmountAbs = callAmountValueForPlayer.add(currentPlayer.getRoundBetAmount());

            BigDecimal roundBetAmount = currentPlayer.getRoundBetAmount();
            BigDecimal actionAmount;
            PlayerGameActionType actionType = userActionDTO.getCurrentRoundAction();

            if (!onBeforePlayerAction(actionType, callAmountValueForPlayer, roundBetAmount, userActionDTO, currentPlayer)){

                //hoce da izvede akciju a nije izbacio kartu!!!!
                return null;
            }

            switch (actionType) {
                case FOLD:
                    currentPlayer.setActionAmount(BigDecimal.ZERO);
                    break;
                case RAISE:
                    BigDecimal raiseValue = userActionDTO.getBetAmount();//raise iznad tekuceg beta
                    actionAmount = callAmountValueForPlayer.add(raiseValue);//call amount je koliko ovaj igrac ima do call amounta, action amount je koliko treba da izjednaci bet i raise preko toga


                    //izracunaj max rasie ostalih igraca!!!
                    BigDecimal playersMaxRaise = BigDecimal.ZERO;
                    for (PlayerData playerData : this.tableGame.getPlayers()) {
                        BigDecimal value = this.calculateCallAmount(playerData);
                        if (playerData.getAction() == PlayerGameActionType.FOLD){
                            continue;
                        }
                        if (playersMaxRaise.compareTo(playerData.getUser().getAmount().subtract(value)) < 0 && !playerData.getUser().getUuid().equals(currentPlayer.getUser().getUuid())) {
                            playersMaxRaise = playerData.getUser().getAmount().subtract(value);
                        }
                    }

                    if (raiseValue.compareTo(this.minRaiseValue) <0) {
                        //dva specijalna slucaj, ako je manje od min raise ali ide all-in onda dopustamo
                        BigDecimal currentUserAmount = currentPlayer.getUser().getAmount();
                        if ( actionAmount.compareTo(currentUserAmount) == 0 ){
                            System.out.println("specijalan slucaj 1, raise manje od min ali ide all-in");
                        }
                        else if (actionAmount.compareTo(currentUserAmount) < 0 && actionAmount.compareTo(callAmountValueForPlayer.add(playersMaxRaise))==0 ){
                            System.out.println("specijalan slucaj 2, niko nema za min raise ali tekuci igrac ima vise od ostalih. Dozvoli mu da izjednaci raise od ostalih");
                        }
                        else {
                           throw new BadRequestException("Invalid raise value");
                        }
                    }
                    //sko je call value vece od balanse igrace, proveri pa odkomentarisi ovo ispod
                    else if(currentPlayer.getAction()==PlayerGameActionType.RAISE && callAmountValueForPlayer.compareTo(currentPlayer.getUser().getAmount())> 0){
                       // NIJE DOBRO throw new BadRequestException("Invalid raise value");
                    }

                    if (raiseValue.compareTo(playersMaxRaise)>0 || raiseValue.compareTo(this.getMaxRaiseValue(currentPlayer)) > 0) {
                        return null;
                    }


                    if (currentPlayer.getUser().getAmount().compareTo(actionAmount) <= 0) {

                        if (currentPlayer.getUser().getAmount().compareTo(callAmountValueForPlayer.add(raiseValue))  < 0 ) {
                            raiseValue = currentPlayer.getUser().getAmount().subtract(callAmountValueForPlayer); //stavi raise na vrednost koji moze
                        }

                        currentPlayer.setAction(PlayerGameActionType.ALL_IN);

                        currentPlayer.setActionUuid(UUID.randomUUID().toString());
                        actionAmount = callAmountValueForPlayer.add(raiseValue);
                    }

                    this.minRaiseValue = (currentPlayer.getRoundBetAmount().add(actionAmount));//   .subtract(callAmountAbs);//  raiseValue.multiply(BigDecimal.valueOf(2));

                    this.addToPotValue(actionAmount, currentPlayer);
                    currentPlayer.addBetAmount(actionAmount);
                    roundBetAmount = roundBetAmount.add(actionAmount);
                    currentPlayer.setActionAmount(actionAmount);
                    currentPlayer.getUser().addAmount(actionAmount.negate());
                    currentPlayer.setRoundBetAmount(roundBetAmount);
                    break;
                case CHECK:
                    if ( !(callAmountValueForPlayer.compareTo(BigDecimal.ZERO) == 0)) { //CHECK moze da radi samo ako neko drugi nije radio RAISE
                        return null;
                    }
                    currentPlayer.setActionAmount(BigDecimal.ZERO);
                    break;
                case CALL:

                    actionAmount = callAmountValueForPlayer;
                    if (currentPlayer.getUser().getAmount().compareTo(callAmountValueForPlayer) <= 0) {
                        currentPlayer.setAction(PlayerGameActionType.ALL_IN);
                        currentPlayer.setActionUuid(UUID.randomUUID().toString());
                        actionAmount = currentPlayer.getUser().getAmount();

                    }
                    this.addToPotValue(actionAmount, currentPlayer);
                    currentPlayer.addBetAmount(actionAmount);
                    currentPlayer.setActionAmount(actionAmount);
                    currentPlayer.getUser().addAmount(actionAmount.negate());
                    roundBetAmount = roundBetAmount.add(actionAmount);
                    currentPlayer.setRoundBetAmount(roundBetAmount);

                    break;
            }
            if (this.turnTimer != null) {
                this.turnTimer.cancel();
                this.turnTimer = null;
            }
            if (currentPlayer.getAction() != PlayerGameActionType.ALL_IN) {
                currentPlayer.setAction(userActionDTO.getCurrentRoundAction());
                currentPlayer.setActionUuid(UUID.randomUUID().toString());
            }
            currentPlayer.setActionCount(currentPlayer.getActionCount() + 1);
            currentPlayer.setHasPlayed(true);
            currentPlayer.setNumDefaultAction(0);
            currentPlayer.setLastActionTime(new Date().getTime());

            this.addMessage(new ActionInternalDTO(currentPlayer, this.tableGame.getState(), currentPlayer.getAction(), roundBetAmount));

            this.checkAndSetNext();

            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid, currentPlayer.getActionUuid().toString());

            tableGameActionResultDTO.setTime(new Date());
            List<GameResultDTO> results = this.generateGameStateData();
            tableGameActionResultDTO.setGameResults(results);

            logAdvanced("USER " + user.getLogin() + " ACTION START END");
            return tableGameActionResultDTO;
        }
        finally {
            gameLock.unlock();
        }

    }

    @Override
    public boolean doubleAllIn(DoubleAllInDTO doubleAllInDTO){
        gameLock.lock();
        try {
            if(this.tableGame.getState()!=TableGameStatus.ALL_IN_DIALOG){
                return false;
            }
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());


            if (!oUser.isPresent()){// IGOR ISPRAVKA || !(this.tableGame.getState() == TableGameStatus.PREFLOP || this.tableGame.getState() == TableGameStatus.FLOP || this.tableGame.getState() == TableGameStatus.TURN )) {
                return false;
            }
            User user = oUser.get();


            boolean result = false;
            for (PlayerData playerData : this.tableGame.getPlayers()) {
                if (user.getUuid().equals(playerData.getUser().getUuid())) {
                    if (!playerData.isAskedForDouble() && playerData.getAction()!=PlayerGameActionType.FOLD){
                        playerData.setDoubleAllIn(doubleAllInDTO.isDoubleAllIn());
                        playerData.setAskedForDouble(true);
                        result = true;
                        publishState();
                        this.checkToBreakTimerOnDoubleDialog(); // ovo je za sad zakomentarisano posto nisam 100% siguran... trenutno ALL_IN_DIALOG se zavrsava uvek polse 30s
                    }
                    break;
                }
            }

            return result;
        }
        finally {
            gameLock.unlock();
        }
    }

    //check za Pineapple da ne sme u flopu da radinista dok ne izbaci kartu
    protected abstract boolean onBeforePlayerAction(PlayerGameActionType actionType, BigDecimal callAmountValue, BigDecimal roundBetAmount, UserActionDTO userActionDTO, PlayerData currentPlayer);

    //vraca userId
    @Override
    public Long playerPing() {

        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {
                return 0l;
            }

            User newUser = oUser.get();

            for (PlayerData playerData : this.tableGame.getPlayers()) {
                if (newUser.getUuid().equals(playerData.getUser().getUuid())) {
                    playerData.setLastActionTime(new Date().getTime());
                    break;
                }
            }

            for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
                if (newUser.getUuid().equals(newPlayer.getUser().getUuid())) {
                    newPlayer.setLastActionTime(new Date().getTime());
                    break;
                }
            }
            return  newUser.getId();
        }
        finally {
            gameLock.unlock();
        }

        //SAD JE SCHEDULED
       // this.checkTimeoutPlayers();

       // return this.getCurrentTableGameState();
    }

    @Override
    public TableGameActionResultDTO getCurrentTableGameState() {
        gameLock.lock();
        try {

            // OVO JE TEST BILO
//            try {
//                Thread.sleep(3050);
//            }  catch (Exception ex){}

            TableGameActionResultDTO tableGameActionResultDTO = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);//generate and return to front

            tableGameActionResultDTO.setTime(new Date());
            List<GameResultDTO> results;

            if(this.tableGame.getState() == TableGameStatus.SHOW_WINNERS){
                logAdvanced("START GET CURRENT TABLE STATE FOR STATE SHOW WINNERS");
                results =  cloneGameResultsDTO( this.currentWinnerResult);

                long timeLeft = 0;
                if(this.tableGame.getStateExpectedDuration()>0){
                    long currentTime = new Date().getTime();
                    timeLeft = tableGame.getStartStateTime()+tableGame.getStateExpectedDuration() - currentTime;

                }
                boolean hasThisResult = false;

                Iterator<GameResultDTO> gmIterator = results.iterator();

                while (gmIterator.hasNext())
               // for (GameResultDTO gameResultDTO: results)
                {
                    GameResultDTO gameResultDTO =gmIterator.next();
                    if (gameResultDTO.getType() == GameResultType.GAME_STATE_TIME_LEFT){
                        gameResultDTO.setValue(String.valueOf(timeLeft));
                        hasThisResult = true;
                        break;
                    }
                }
                if (hasThisResult==false) {
                    results.add(new GameResultDTO(GameResultType.GAME_STATE_TIME_LEFT, String.valueOf(timeLeft)));
                }
                logAdvanced("END GET CURRENT TABLE STATE FOR STATE SHOW WINNERS");

            }
            else {
                results  = cloneGameResultsDTO(this.generateGameStateData());
                results.add(new GameResultDTO(GameResultType.GAME_STATE_COUNTER, this.tableGame.getStateCounter().toString()));

            }

            tableGameActionResultDTO.setGameResults(results);

            return tableGameActionResultDTO;
        }
        finally {
            gameLock.unlock();
        }
    }

    protected   List<GameResultDTO> cloneGameResultsDTO(List<GameResultDTO> originalList){
        List<GameResultDTO> clonedList = new ArrayList<GameResultDTO>();
        Iterator<GameResultDTO> gmIterator = originalList.iterator();
        while (gmIterator.hasNext()) {
            GameResultDTO original = gmIterator.next();
            clonedList.add(new GameResultDTO(original.getType(), original.getValue()));

        }
        return clonedList;
    }

    @Override
    public TableGameActionResultDTO onJoinTable()
    {
        //VAZNO!!!! AKO JE ZAKLJUCAN STO TO SE PROVERAVA U CASINO MANAGER SERVISU, PRE OVOG POZIVA!!!

        //logAdvanced("ON JOIN TABLE BEFORE LOCK ");
        gameLock.lock();
        try {
           // logAdvanced("ON JOIN TABLE INSIDE LOCK ");
            if (tableGame != null && tableGame.getState() == TableGameStatus.WAITING_FOR_PLAYERS) {
                if (tableGame.getPlayersToLeave() != null && tableGame.getPlayersToLeave().size() > 0) {
                    tableGame.getPlayersToLeave().clear();
                }
            }
            TableGameActionResultDTO result = getCurrentTableGameState();
            List<GameResultDTO> gameResults = result.getGameResults();
            JsonConverterUtil jsonConverter = new JsonConverterUtil();
            String chatJson =  jsonConverter.convertObjectToJson(this.tableGame.getPublicActions());
            gameResults.add(new GameResultDTO(GameResultType.GAME_CHAT_JSON, chatJson));
            result.setGameResults(gameResults);

            return result;

        }
        finally {
           // logAdvanced("ON JOIN TABLE RELEASING LOCK ");
            gameLock.unlock();
        }
    }

    @Override
    public BigDecimal addChips(BuyInRequestDTO data){

        gameLock.lock();
        try {

            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {
                throw new BadRequestException("Unknown user");
            }

            User user = oUser.get();
            logAdvanced("USER " + user.getLogin() + " ADD CHIPE REQUEST ");
           // System.out.println("request from user " + user.getLogin() + " to add chips: " + data.buyIn);
            PlayerData currentPlayer = null;
            //zbog buga nekada igracu u statusu NEW PLAYER igra igru
            Boolean isPlayingGame = false;
            if (this.tableGame.getPlayers().size() != 0) {

                for (PlayerData playerData : this.tableGame.getPlayers()) {
                    if (playerData.getUser().getUuid().equals(user.getUuid())) {

                        currentPlayer = playerData;
                        isPlayingGame = true;
                        break;
                    }
                }
            }
            // currentPlayer =      this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex());

            if (currentPlayer == null && this.tableGame.getNewPlayers() != null) {

                for (PlayerData playerData : this.tableGame.getNewPlayers()) {
                    if (playerData.getUser().getUuid().equals(user.getUuid())) {

                        currentPlayer = playerData;
                        break;
                    }
                }
            }

            if (currentPlayer == null && this.tableGame.getNoFundsPlayers() != null) {

                for (PlayerData playerData : this.tableGame.getNoFundsPlayers()) {
                    if (playerData.getUser().getUuid().equals(user.getUuid())) {

                        currentPlayer = playerData;
                        break;
                    }
                }
            }

            if (currentPlayer == null) {
                throw new BadRequestException("Unknown player");
            }

            //dve dodatne provere mart 2021, ako je uradio sit out u showdown, jos uvek ce biti u listi plaers ali ce biti i u players to leave listi
            //takodje bice mu zatvorena sesija u ovom trenutku!!!!
            boolean isPlayerToLeave = false;
            if (this.tableGame.getPlayersToLeave()!=null) {
                for (PlayerData playerData : this.tableGame.getPlayersToLeave()) {
                    if (playerData.getUser().getUuid().equals(user.getUuid())) {
                        isPlayerToLeave = true;
                        break;
                    }
                }
            }
            if (isPlayerToLeave){
                throw new BadRequestException("Cannot add chips, player left");
            }
            if (currentPlayer.getUser().getUserTableSession().getEndTime()!=null){
                throw new BadRequestException("Cannot add chips, player session is closed");
            }
            //kraj izmena mart 2021

            if(currentPlayer.getRole() == PlayerGameRole.NO_FUNDS){
               try {
                   userTableSessionService.addChipsToTable(currentPlayer.getUser().getUserTableSession(), data.getBuyIn());//TODO: pitanje za Igora- mozda treba da se vrati da li je operacija uspesna?
                   Iterator<PlayerData> playerDataIterator = this.tableGame.getNoFundsPlayers().iterator();
                   while (playerDataIterator.hasNext()) {
                       PlayerData noFundsPlayer = playerDataIterator.next();

                       if (noFundsPlayer.getUser().getUuid().equals(currentPlayer.getUser().getUuid())) {
                           playerDataIterator.remove();
                           break;
                       }
                   }


                   if (tableGame.getState() == TableGameStatus.WAITING_FOR_PLAYERS) {
                       currentPlayer.setType(PlayerType.ACTIVE);
                       this.tableGame.getPlayers().add(currentPlayer);
                       Collections.sort(this.tableGame.getPlayers());

                       if (this.tableGame.getPlayers().size() > 1) {
                           this.setStateAfterDelay(TableGameStatus.START_GAME, 1000);
                       }

                   } else {
                       currentPlayer.setRole(PlayerGameRole.NEW_PLAYER);
                       currentPlayer.setType(PlayerType.RETURNING_NO_FUNDS);
                       this.tableGame.getNewPlayers().add(currentPlayer);
                   }
               }
               catch (Exception ex) {
                   System.out.println("Nije uspeo da doda cipove 1!!!!");
               }


            }else if( isPlayingGame==false && currentPlayer.getRole() == PlayerGameRole.NEW_PLAYER) {
                try {
                    userTableSessionService.addChipsToTable(currentPlayer.getUser().getUserTableSession(), data.getBuyIn());
                }
                catch (Exception ex){
                    System.out.println("Nije uspeo da doda cipove 2");
                }
            } else {
                currentPlayer.setHasSentAddChipsRequest(true);
                for (BuyChipsRequest chipsRequest: this.requestsToAddChips){
                    if(currentPlayer.getUser().getUuid().equals(chipsRequest.getUserUuid())){

                        return currentPlayer.getUser().getUserTableSession().getCurrentBalance();
                    }
                }
                this.requestsToAddChips.add(new BuyChipsRequest(currentPlayer.getUser().getUserTableSession(), data.getBuyIn(), currentPlayer.getUser().getUuid()));
            }

            return currentPlayer.getUser().getUserTableSession().getCurrentBalance();
        }
        finally {
            gameLock.unlock();
        }
    }


    @Override
    public void sendMessage(MessageRequestDTO dto) {

        gameLock.lock();
        try {
            Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

            if (!oUser.isPresent()) {
                return;
            }

            User newUser = oUser.get();

            ActionInternalDTO message = null;

            for (PlayerData playerData : this.tableGame.getPlayers()) {
                if (newUser.getUuid().equals(playerData.getUser().getUuid())) {
                    message = new ActionInternalDTO(playerData, this.tableGame.getState(), MessageType.PLAYER_MESSAGE, dto.getMessage());

                    break;
                }
            }

            for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
                if (newUser.getUuid().equals(newPlayer.getUser().getUuid())) {
                    message = new ActionInternalDTO(newPlayer, this.tableGame.getState(), MessageType.PLAYER_MESSAGE, dto.getMessage());
                    break;
                }
            }
            if(message!=null){
                this.addMessage(message);
            }

        }
        finally {
            gameLock.unlock();
        }
    }

    @Async
    @Transactional
    public abstract void initGame(Game game);

    public abstract long getPlayerActionTime();

    protected abstract void createDeck();

    protected abstract void shuffleDeck();

    protected abstract void checkAndSetNext();

    protected abstract boolean checkForEndRound();

    protected abstract void setState(TableGameStatus newState);

    protected abstract void dealCards();

    protected abstract void defaultTurnAction();

    protected abstract void preparePlayersForNewTurn();

    protected abstract void drawCommunityCard();

    protected abstract void setNewActivePlayer();

    protected abstract int showPlayersCardsAndShowWinners();

    protected abstract WinnerData determineWinner(PotData potData, ArrayList<Card> communityCards,boolean secondCommunityCards);

    protected abstract void updateUserAmount(WinnerData winnerData);

    //protected abstract void saveAndPrepareForNextGame();

//    protected abstract long getMaxRaiseValue(PlayerData player);

    protected abstract TableGameInternalDTO createNewTableGame(Game game);

    protected abstract void runTurnTimer();

    protected void setUpPlayerRoles(){


//        if (this.tableGame.getPlayers().size()<2)
//        {
//            System.out.println("STANI OVDE!!!!");
//        }

        int newPlayerCount = this.tableGame.getNewPlayers().size();
        if (this.tableGame.getNewPlayers().size() > 0) {//proveri da li je neko seo za sto u toku predhodne partije

            Iterator<PlayerData> queue = this.tableGame.getNewPlayers().iterator();
            while (queue.hasNext()) {
                PlayerData player = queue.next();
                this.tableGame.getPlayers().add(player);
                Collections.sort(this .tableGame.getPlayers());
                queue.remove();
            }

        }


        int dealerIndex = 0;
        if(newPlayerCount==0 || newPlayerCount == this.tableGame.getPlayers().size()){

            for (PlayerData player : this.tableGame.getPlayers()) {
                player.setHasPaidToPlayNext(true);
                if(player.getRole()==PlayerGameRole.NEW_PLAYER){
                    player.setRole(PlayerGameRole.NONE);
                    player.setHasPaidBigBlind(true);
                }

            }

            if(this.tableGame.getLastDealerSeatNum() != null){
                for(int i=0; i<this.tableGame.getPlayers().size(); i++){
                    PlayerData currentPlayer = this.tableGame.getPlayers().get(i);
                    if(currentPlayer.getSeatNumber()==this.tableGame.getLastDealerSeatNum()){
                        dealerIndex = (i+1)%this.tableGame.getPlayers().size();
                        break;
                    }else if(currentPlayer.getSeatNumber()>this.tableGame.getLastDealerSeatNum()){
                        dealerIndex = i;
                        break;
                    }
                }

            }
        }else {
            for(int i=0; i<this.tableGame.getPlayers().size(); i++){
                PlayerData currentPlayer = this.tableGame.getPlayers().get(i);
                if(currentPlayer.getSeatNumber()==this.tableGame.getLastDealerSeatNum()){
                    for(int j = 1; j<this.tableGame.getPlayers().size()+1;j++){
                        PlayerData potentialDealer = this.tableGame.getPlayers().get((i+j)%this.tableGame.getPlayers().size());
                        if(potentialDealer.getRole()!=PlayerGameRole.NEW_PLAYER){
                            dealerIndex = (i+j)%this.tableGame.getPlayers().size();
                            break;
                        }
                    }
                    break;
                }else if(currentPlayer.getSeatNumber()>this.tableGame.getLastDealerSeatNum()){
                    if(currentPlayer.getRole()!=PlayerGameRole.NEW_PLAYER){
                        dealerIndex = i;
                    }else {
                        for(int j = 0; j<this.tableGame.getPlayers().size();j++){
                            PlayerData potentialDealer = this.tableGame.getPlayers().get((i+j)%this.tableGame.getPlayers().size());
                            if(potentialDealer.getRole()!=PlayerGameRole.NEW_PLAYER){
                                dealerIndex = (i+j)%this.tableGame.getPlayers().size();
                                break;
                            }
                        }
                    }
                    break;
                }
            }
        }

        for(PlayerData playerData: this.tableGame.getPlayers()){
            playerData.setGameStartAmount(playerData.getUser().getAmount());
        }

        this.tableGame.getPlayers().get(dealerIndex).setDealer(true);
        this.tableGame.setLastDealerSeatNum(this.tableGame.getPlayers().get(dealerIndex).getSeatNumber());

        int smallBlindIndex = (dealerIndex + 1)%this.tableGame.getPlayers().size();
        for(int i = dealerIndex + 1; i< dealerIndex+1+this.tableGame.getPlayers().size();i++){
            if(this.tableGame.getPlayers().get(i%this.tableGame.getPlayers().size()).getRole()!=PlayerGameRole.NEW_PLAYER){
                smallBlindIndex = i%this.tableGame.getPlayers().size();
                break;
            }
        }

        this.tableGame.getPlayers().get(smallBlindIndex).setRole(PlayerGameRole.SMALL_BLIND);
        this.tableGame.getPlayers().get(smallBlindIndex).setRoundBetAmount(BigDecimal.valueOf(this.tableGame.getSmallBlind()));// ovde treba da se ovom playeru smanji pare za small blind
        this.tableGame.getPlayers().get(smallBlindIndex).setBetAmount(BigDecimal.valueOf(this.tableGame.getSmallBlind().longValue()));
        this.tableGame.getPlayers().get(smallBlindIndex).getUser().addAmount(BigDecimal.valueOf(-this.tableGame.getSmallBlind().longValue()));
        String smallBlindMessage = "<user>"+this.tableGame.getPlayers().get(smallBlindIndex).getUser().getNickname()+"</user>" + " posted " + "<currency>"+this.tableGame.getSmallBlind().longValue()+ "$</currency>" + " small blind";
        this.addMessage(new ActionInternalDTO(this.tableGame.getPlayers().get(smallBlindIndex), this.tableGame.getState(),MessageType.SYSTEM_MESSAGE, smallBlindMessage));
        int bigBlindIndex = (smallBlindIndex + 1)%this.tableGame.getPlayers().size();
        this.tableGame.getPlayers().get(bigBlindIndex).setRole(PlayerGameRole.BIG_BLIND);
        this.tableGame.getPlayers().get(bigBlindIndex).setRoundBetAmount(BigDecimal.valueOf(this.tableGame.getBigBlind()));// ovde treba da se ovom playeru smanji pare za big blind
        this.tableGame.getPlayers().get(bigBlindIndex).setBetAmount(BigDecimal.valueOf(this.tableGame.getBigBlind().longValue()));
        this.tableGame.getPlayers().get(bigBlindIndex).getUser().addAmount( BigDecimal.valueOf(-this.tableGame.getBigBlind().longValue()));
        this.tableGame.getPlayers().get(bigBlindIndex).setHasPaidBigBlind(true);
        String bigBlindMessage = "<user>"+this.tableGame.getPlayers().get(bigBlindIndex).getUser().getNickname() +"</user>" + " posted "+ "<currency>" + this.tableGame.getBigBlind().longValue() +"$</currency>" + " big blind";
        this.addMessage(new ActionInternalDTO(this.tableGame.getPlayers().get(bigBlindIndex), this.tableGame.getState(),MessageType.SYSTEM_MESSAGE, bigBlindMessage));
        this.tableGame.setPots(new ArrayList<>());
        PotData mainPot = new PotData();
        mainPot.setCurrentBet(BigDecimal.valueOf(this.tableGame.getBigBlind()));
        mainPot.setValue(BigDecimal.valueOf(this.tableGame.getBigBlind().longValue()+this.tableGame.getSmallBlind().longValue()));
        mainPot.getPlayersUuid().add(this.tableGame.getPlayers().get(smallBlindIndex).getUser().getUuid());
        mainPot.getPlayersUuid().add(this.tableGame.getPlayers().get(bigBlindIndex).getUser().getUuid());

        this.tableGame.setRoundPot(BigDecimal.ZERO);


        Iterator<PlayerData> playerDataIterator = this.tableGame.getPlayers().iterator();
        while (playerDataIterator.hasNext()) {
            PlayerData player = playerDataIterator.next();
            if (player.getRole() == PlayerGameRole.NEW_PLAYER) {
                if (!player.isHasPaidToPlayNext()) {
                    this.tableGame.getNewPlayers().add(player);
                    playerDataIterator.remove();
                } else if (!player.isHasPaidBigBlind()) {
                    player.setHasPaidBigBlind(true);
                    mainPot.addValue(BigDecimal.valueOf(this.tableGame.getBigBlind()));
                    mainPot.getPlayersUuid().add(player.getUser().getUuid());
                    player.setRoundBetAmount(BigDecimal.valueOf(this.tableGame.getBigBlind()));
                    player.setBetAmount(BigDecimal.valueOf(this.tableGame.getBigBlind().longValue()));
                    player.getUser().addAmount(BigDecimal.valueOf(-this.tableGame.getBigBlind().longValue()));
                    bigBlindMessage = "<user>"+ player.getUser().getNickname()+"</user>" + " posted " + "<currency>"+ this.tableGame.getBigBlind().longValue()+"$</currency>" + " big blind";
                    this.addMessage(new ActionInternalDTO(player, this.tableGame.getState(),MessageType.SYSTEM_MESSAGE, bigBlindMessage));

                }

            }
        }


        this.tableGame.getPots().add(mainPot);

    }

    protected void saveAndPrepareForNextGame(){

        this.tableGame.setAllPlayersActions( new ArrayList<>());
        this.tableGame.setPublicActions(new ArrayList<>());

        int weekNr =  DateUtil.getCurrentIsraeliWeekNr();

        //proveri da li je promenjena nedelja, ako jeste pozatvaraj im sesije i kreiraj nove
        if (this.tableGame.getWeekNr()!= weekNr){

            List<PlayerData> allPlayers = new ArrayList<>();
            allPlayers.addAll(tableGame.getPlayers());
            allPlayers.addAll(tableGame.getNewPlayers());
            allPlayers.addAll(tableGame.getNoFundsPlayers());

            for (PlayerData playerData: allPlayers){
                if (playerData.getUser().getUserTableSession().getWeekNr()!= weekNr){
                   playerData.getUser().setUserTableSession(  userTableSessionService.switchToNewWeekSession(playerData.getUser().getUserTableSession()));
                }
            }
        }

        this.addChipsToPlayers();

        Iterator<PlayerData> playerDataIterator = this.tableGame.getPlayers().iterator();
        while (playerDataIterator.hasNext()) {
            PlayerData player = playerDataIterator.next();
            if (player.isDealer()) {
                this.tableGame.setLastDealerSeatNum(player.getSeatNumber());
            }
            if (player.getRole() != PlayerGameRole.NEW_PLAYER) {
                player.setRole(PlayerGameRole.NONE);
            }
            this.publishStateOnUserUuid(player.getUser().getUuid().toString(),PlayerSignalType.END_GAME);
            player.setAction(PlayerGameActionType.NOT_DEFINED);
            player.setActionCount(0);
            player.setActionUuid(UUID.randomUUID().toString());
            player.setRoundBetAmount(BigDecimal.ZERO);
            player.setBetAmount(BigDecimal.ZERO);
            player.setWinner(false);
            player.setWinAmount(BigDecimal.ZERO);
            player.setDealer(false);
            player.setHasPlayed(false);
            player.setActivePlayer(false);
            player.setPrevActivePlayer(false);
            player.setDoubleAllIn(false);
            player.setAskedForDouble(false);
            player.discardHand();
            boolean shouldRemove = false;
            if (this.tableGame.getPlayersToLeave().size() > 0) {
                Iterator<PlayerData> playerLeftIterator = this.tableGame.getPlayersToLeave().iterator();
                while (playerLeftIterator.hasNext()) {
                    PlayerData playerLeft = playerLeftIterator.next();
                    if (playerLeft.getUser().getUuid().equals(player.getUser().getUuid())) {
                        shouldRemove = true;
                        playerLeftIterator.remove();
                        break;
                    }
                }
            }
            long currentDate = new Date().getTime();
            if (currentDate - player.getLastActionTime() > this.TIMEOUT_TIME) {
                shouldRemove = true;
            }
            if (shouldRemove) {
                closePlayerTableSession(player, "Remove inactive player or player to leave from the game, function saveAndPrepareForNextGame");
                playerDataIterator.remove();
                continue;
            }
            if (player.getUser().getAmount().compareTo(BigDecimal.valueOf(getCasinoTable().getBigBlind())) < 0) {
                playerDataIterator.remove();
                player.setRole(PlayerGameRole.NO_FUNDS);
                player.setType(PlayerType.NO_FUNDS);
                player.setLastActionTime(new Date().getTime());
                this.tableGame.getNoFundsPlayers().add(player);

            }

        }

        this.checkAndFixAllSeats();


    }

    private static BigDecimal  MAX_BIG_DECIMAL = BigDecimal.valueOf(1000000000000l);

    private BigDecimal getMaxRaiseValue(PlayerData player){

        BigDecimal maxRaiseValue = MAX_BIG_DECIMAL;

        switch (this.getCasinoTable().getType()){
            case NO_LIMIT:
                maxRaiseValue = MAX_BIG_DECIMAL;
                break;
            case POT_LIMIT:
                BigDecimal value = this.calculateCallAmount(player);
                for(PotData potData:this.tableGame.getPots()){
                    value = value.add(potData.getValue());
                }
                maxRaiseValue = value;
                break;
            case FIX_LIMIT:
                maxRaiseValue = BigDecimal.valueOf(this.getCasinoTable().getBigBlind());
                break;
        }

        return maxRaiseValue;
    }


    private void playerCheckForCards(){
        boolean shouldGoToPreflop = true;
        for (PlayerData playerData : this.tableGame.getPlayers()) {
            if (!playerData.isHasCards()) {
                shouldGoToPreflop = false;
                break;
            }
        }
        if(shouldGoToPreflop && this.tableGame.getState() == TableGameStatus.START_GAME){
            this.setStateAfterDelay(TableGameStatus.PREFLOP, 100);//promeni stanje na PREFLOP
        }

    }

    protected void signalPlayerForCards(){

        gameLock.lock();
        try {
            for (PlayerData playerData : this.tableGame.getPlayers()) {
                playerData.setHasCards(false);
                this.publishStateOnUserUuid(playerData.getUser().getUuid().toString(),PlayerSignalType.NEW_CARDS);
            }
            List<GameResultDTO> results = this.generateGameStateData();

            //dodaj signal za karte
            results.add(new GameResultDTO(GameResultType.SIGNAL_FOR_CARDS, "true"));

            publishData(results);
        }
        finally {
            gameLock.unlock();
        }

    }

    protected void saveAndResetJackpot(PlayerData winner, int weekNr){
        try {
            JackpotHistory jackpotHistory = new JackpotHistory();

            jackpotHistory.setJackpotPrize(this.casinoTable.getCurrentJackpot());
            jackpotHistory.setUser(winner.getUser().getUser());
            jackpotHistory.setTableGameId(tableGame.getId());
            jackpotHistory.setWeekNr(weekNr);

            jackpotHistoryRepository.save(jackpotHistory);


        }catch (Exception e){
            logger.error(e.getMessage(), e);
        }

        this.resetJackpot(casinoTable);
    }


    protected void resetJackpot(CasinoTable casinoTable)
    {
        casinoTable.setCurrentJackpot(BigDecimal.ZERO);

        casinoTable.setNextJackpot(getRandomValueForNextJackpot(casinoTable));

        //proveri status u bazi. Ovo nije dobro resenje ali sta da radimo
        Optional<CasinoTable> oCasinoTableFormDB = casinoTableRepository.findById(this.getCasinoTable().getId());
        if (oCasinoTableFormDB.isPresent()) {
            CasinoTable casinoTableFormDB = oCasinoTableFormDB.get();
            if (casinoTableFormDB.getStatus()!=casinoTable.getStatus()){
                casinoTable.setStatus(casinoTableFormDB.getStatus());
            }

        }

        casinoTableRepository.save(casinoTable);
    }

    protected void addToJackpotValue(CasinoTable casinoTable, BigDecimal value)
    {

        updateCasinoTableFromDatabase();
        casinoTable.setCurrentJackpot(casinoTable.getCurrentJackpot().add(value));
        if(casinoTable.getCurrentJackpot().compareTo(BigDecimal.valueOf(casinoTable.getJackpotMax())) > 0){
            casinoTable.setCurrentJackpot( BigDecimal.valueOf(casinoTable.getJackpotMax()));
        }

        Optional<CasinoTable> oCasinoTableFormDB = casinoTableRepository.findById(this.getCasinoTable().getId());
        if (oCasinoTableFormDB.isPresent()) {
            CasinoTable casinoTableFormDB = oCasinoTableFormDB.get();
            if (casinoTableFormDB.getStatus()!=casinoTable.getStatus()){
                casinoTable.setStatus(casinoTableFormDB.getStatus());
            }

        }

        casinoTableRepository.save(casinoTable);
    }

    protected BigDecimal getRandomValueForNextJackpot(CasinoTable casinoTable)
    {
        BigDecimal random =  BigDecimal.valueOf(casinoTable.getJackpotMin()  + (int) (Math.random()*(casinoTable.getJackpotMax() - casinoTable.getJackpotMin())));
        return random;
    }

    protected boolean checkForJackpot(CasinoTable casinoTable)
    {
        return casinoTable.getNextJackpot().compareTo(casinoTable.getCurrentJackpot()) <= 0;
    }

    protected PlayerData checkForJackpotWinner(){
        PlayerData winner = null;
        System.out.println("Jackpot ce biti na: " + this.casinoTable.getNextJackpot());

        if(this.checkForJackpot(this.casinoTable)){

            List<PlayerData> potentialPlayers = new ArrayList<>();
            long now = new Date().getTime();
            for(PlayerData playerData: this.tableGame.getPlayers()){
                if(now - this.MIN_PLAYER_TIME_FOR_JACKPOT > playerData.getJoinedTableTime()){
                    potentialPlayers.add(playerData);
                }
            }
            if(potentialPlayers.size()>0){
                int winnerIndex =(int) Math.floor(Math.random() * potentialPlayers.size()); // TODO: mozda treba se promeni?
                winner = potentialPlayers.get(winnerIndex);
                String message = "<winner>"+ winner.getUser().getNickname()+"</winner>" + " wins jackpot " + "<currency>"+ this.casinoTable.getCurrentJackpot() + "$</currency>" ;

                this.addMessage(new ActionInternalDTO(winner,this.tableGame.getState(),MessageType.SYSTEM_MESSAGE,message));
                winner.getUser().addAmount(this.casinoTable.getCurrentJackpot());

               // winner.setWinAmount(this.casinoTable.getCurrentJackpot());
                if (winner.getWinAmount() == null) {
                    winner.setWinAmount(this.casinoTable.getCurrentJackpot());
                }
                else {
                    winner.setWinAmount(winner.getWinAmount().add(this.casinoTable.getCurrentJackpot()));
                }

                winner.setWinner(true);
                System.out.println("JACKPOT !!!!!");
            }


        }

        return  winner;
    }

    @Scheduled(fixedDelay = 10000, initialDelay = 20000)
    public void checkNewPlayersInWaitingAndChangedPassword(){
        gameLock.lock();
        try {

            updateCasinoTableFromDatabase();

//            CasinoTable  fromDb = casinoTableRepository.findOneByUuid(this.casinoTable.getUuid()).get();
//            updateCasinoTableLockAndEntryCode();

            if(this.tableGame.getState()==TableGameStatus.WAITING_FOR_PLAYERS){
                if (this.tableGame.getPlayers().size()+ this.tableGame.getNewPlayers().size() > 1) {//(players.size()>1){
                    this.setStateAfterDelay(TableGameStatus.START_GAME, 100);
                }
            }
        }
        finally {
            gameLock.unlock();
        }
    }


    protected void updateCasinoTableFromDatabase(){

        CasinoTable fromDb = casinoTableRepository.findOneByUuid(this.casinoTable.getUuid()).get();
        this.updateJackpotFromDb(fromDb);
        this.updateCasinoTableLockAndEntryCode(fromDb);
    }

    private void updateJackpotFromDb(CasinoTable fromDb)
    {
        gameLock.lock();
        try {
            //ako je neko promeni vrednost jackpota u bazi

            if (fromDb.getJackpotMax() != tableGame.getCasinoTable().getJackpotMax()
                    || fromDb.getJackpotMin() != tableGame.getCasinoTable().getJackpotMin()
                    || fromDb.getNextJackpot().compareTo(tableGame.getCasinoTable().getNextJackpot()) != 0
                    || fromDb.getCurrentJackpot().compareTo(tableGame.getCasinoTable().getCurrentJackpot()) != 0
            ) {
               // logger.debug("MANJAM VREDNOSTI JACKPOTA U BAZI JE PROMENJENO");
                this.casinoTable.setCurrentJackpot(fromDb.getCurrentJackpot());
                this.casinoTable.setNextJackpot(fromDb.getNextJackpot());
                this.casinoTable.setJackpotMax(fromDb.getJackpotMax());
                this.casinoTable.setJackpotMin(fromDb.getJackpotMin());
            }
            else {
               // logger.debug("JACKPOT VREDNOSTI NISU PROMENJENE");
            }
        }
        catch (Exception ex){
            System.out.println();
        }
        finally {
            gameLock.unlock();
        }
    }



    private void updateCasinoTableLockAndEntryCode(CasinoTable fromDb)
    {

        gameLock.lock();
        try {

            Boolean la = fromDb.getLocked();
            Boolean lb = this.casinoTable.getLocked();

            if ((la == null && lb != null) || (la != null && lb == null) || (la != lb)) {
                logger.debug("Menjam locked status stola sa id: " + fromDb.getId() + ", name: " + fromDb.getName() + ". new status: " + fromDb.getLocked());
                this.casinoTable.setLocked(fromDb.getLocked());
                //this.casinoTable.setLockedChangeUuid(UUID.randomUUID().toString());
            }

            String ea = fromDb.getEntryCode();
            String eb = this.casinoTable.getEntryCode();

            if (ea ==null && eb==null){
                //nikom nista
            }
            else if ((ea == null && eb != null) || (ea != null && eb == null) ||  (!ea.equals(eb))) {
                logger.debug("Menjam entry code  stola sa id: " + fromDb.getId() + ", name: " + fromDb.getName() + ". old entry code: " + casinoTable.getEntryCode() + ", new entry code: " + fromDb.getEntryCode());
                this.casinoTable.setEntryCode(fromDb.getEntryCode());
                //this.casinoTable.setLockedChangeUuid(UUID.randomUUID().toString());
            }
        }
        catch (Exception ex){
                System.out.println();
        }
        finally {
            gameLock.unlock();
        }
    }

    @Scheduled(fixedRate = 4100, initialDelay=15000)
    public void checkTimeoutPlayers(){

        gameLock.lock();
        try {
           // logAdvanced("CHECK TIMOUT PLAYERS START");
            boolean hasTimeoutPlayers = false;
            if ((this.tableGame.getState() == TableGameStatus.WAITING_FOR_PLAYERS /*&& this.tableGame.getPlayers().size()+this.tableGame.getNewPlayers().size()>1*/) || this.tableGame.getState() == TableGameStatus.END_GAME) {//NE zbir novih playera posto moze da se desi u trenutku kad dodje nov da izbaci starog ako nije pingovao sto u poslednje vreme
                Iterator<PlayerData> playerDataIterator = this.tableGame.getPlayers().iterator();
                while (playerDataIterator.hasNext()) {
                    PlayerData player = playerDataIterator.next();

                    long currentDate = new Date().getTime();
                    if (currentDate - player.getLastActionTime() > this.TIMEOUT_TIME || player.getNumDefaultAction()>=2) {
                        ///*if (!emptySeats.contains(player.getSeatNumber()))*/ this.emptySeats.add(player.getSeatNumber());
                        hasTimeoutPlayers = true;
                        String message = "<user>"+player.getUser().getNickname()+ "</user>" + " has left the table";
                        this.addMessage(new ActionInternalDTO(player, this.tableGame.getState(),MessageType.SYSTEM_MESSAGE,message));
                        this.publishStateOnUserUuid(player.getUser().getUuid().toString(),PlayerSignalType.YOU_LEFT);
                        closePlayerTableSession(player, "Removing inactive player, function checkTimeoutPlayers, call 1");
                        playerDataIterator.remove();
                    }
                }
            }

            Iterator<ReserveSeat> iteratorSeats = this.reserveSeats.iterator();
            while (iteratorSeats.hasNext()) {
                ReserveSeat currentSeat = iteratorSeats.next();
                long currentTime = new Date().getTime();
                if (currentTime - currentSeat.getTimeReserved() > getPlayerActionTime()) {
                    ///*if (!emptySeats.contains(currentSeat.getSeatNum()))*/ this.emptySeats.add(currentSeat.getSeatNum());
                    hasTimeoutPlayers = true;
                    iteratorSeats.remove();
                }

            }
            if(this.tableGame.getNoFundsPlayers().size()>0){
                Iterator<PlayerData> playerDataIterator = this.tableGame.getNoFundsPlayers().iterator();
                while (playerDataIterator.hasNext()) {
                    PlayerData noFundsPlayer = playerDataIterator.next();

                    long currentDate = new Date().getTime();
                    if (currentDate - noFundsPlayer.getLastActionTime() >2*DEFAULT_TIME_FOR_PLAYER_MOVE) {
                        //this.emptySeats.add(noFundsPlayer.getSeatNumber());
                        hasTimeoutPlayers = true;
                        String message = "<user>"+noFundsPlayer.getUser().getNickname()+"</user>" + " has left the table";
                        this.addMessage(new ActionInternalDTO(noFundsPlayer, this.tableGame.getState(),MessageType.SYSTEM_MESSAGE,message));
                        this.publishStateOnUserUuid(noFundsPlayer.getUser().getUuid().toString(),PlayerSignalType.YOU_LEFT);
                        closePlayerTableSession(noFundsPlayer, "Removing player with no funds, method checkTimeoutPlayers, call 2");
                        playerDataIterator.remove();
                    }
                }
            }


            if (hasTimeoutPlayers) {
                checkAndFixAllSeats();
                //casinoTable.setNrActivePlayers(tableGame.getNumOfSeats() - emptySeats.size());
                this.publishState();
            }

        }
        finally {
            gameLock.unlock();
        }
      //  logAdvanced("CHECK TIMOUT PLAYERS END");

    }



    //check pot se poziva na kraju svake runde, da ispegla pot za igrace koji su prvi betovalu (npr p1 all-in 50, p2 raise 200, p3 fold -> p1 treba da uradi split pota, a nije imao priliku
    // poziva se u jos dva slucaja: kada ostane smao jedan igrac u igrici (pre show winners) i pri ulasko u Showdows
    // limit or destroy pot sme da se radi samo jednom i to na samom kraju, zato sto ce round bet amount igraca koji je limitiran ostati vci, pa bi ga check pot for player zeznuo
    // isEndOfTheGame znaci da igra ili ulazi u stanje ShowWinners ili Showdows, ali jos uvek smo u stanju koje je pozvalo ovu metodu
    // na taj nacin mozemo da proverimo da li so u Preflopu i na osnovu toga da izracunamo commission

    protected void checkPots(){
        logger.debug("pozivam check pots");
        if (tableGame.getPotsLimitedAndCommissionCalculated()==true){
            //vec smo odradili limit,ne sme vise da se dira nista
            logger.debug("pot limit odradjen, ne sme vise da se radi check pot for player");
            return;
        }

        int indexOfFirst = this.indexOfRole(PlayerGameRole.SMALL_BLIND);
        //ovo ce da sredi potove, eventualno prebaci jednog igraca u novi pot
        for (int i = indexOfFirst; i < this.tableGame.getPlayers().size()+indexOfFirst;i++) {
            PlayerData playerData= this.tableGame.getPlayers().get(i%this.tableGame.getPlayers().size());
            if(playerData.getAction()!=PlayerGameActionType.FOLD){
                this.checkPotValueForPlayer(playerData);
            }
        }


//        if (isEndOfTheGame){
//
//            //specijalan slucaj 1 - samo je small i big blind na stolu, ne umanjuj pot, i ne vracaj pare, nema kommisije
//            boolean isSmallAndBigBlindOnlyInPreflop = isSmallAndBigBlindBetOnlyInPreflop();
//
//            if (!isSmallAndBigBlindOnlyInPreflop){
//                limitOrDestroyLastPost();
//            }
//
//            for(PotData potData: this.tableGame.getPots()){
//                //sad izracunaj komisiju za svaki pot, ako je u preflopu nece je biti
//                potData.calculateCommission(isFullJackpot(casinoTable), this.tableGame.getState());
//            }
//
//
//
//        }

//        if (!isSmallAndBigBlindOnlyInPreflop){
//            //ako nije proveri poslednji pot da li treba da se unisti ili ogranici
//            if (isEndOfTheGame) {
//                //samo na kraju partije
//                limitOrDestroyLastPost();
//            }
//            for(PotData potData: this.tableGame.getPots()){
//                //sad izracunaj komisiju za svaki
//                potData.calculateCommission(isFullJackpot(casinoTable));
//            }
//
//        }

//        if(this.tableGame.getState() != TableGameStatus.PREFLOP){
//            for(PotData potData: this.tableGame.getPots()){
//                potData.calculateCommission(isFullJackpot(casinoTable));
//            }
//            this.calculateLastPotCommission();
//        }
//        else {
//            //ako je u preflopu, nema komisije, samo proveri da li je neko ulozio vise od ostalih i smanji za tu sumu
//            this.calculateLastPotCommissionInPreflop();
//        }



    }

    //vazno, sme samo jednom da se pozove!!!!
    protected void limitOrDestroyPotsAndCalculateCommission()
    {
        logger.debug("inside limitOrDestroyPotsAndCalculateCommission. getPotsLimitedAndCommissionCalculated: " + this.tableGame.getPotsLimitedAndCommissionCalculated());

        if (this.tableGame.getPotsLimitedAndCommissionCalculated() == true){
            //ovo je vec uradjeno, verovatno u Showdown, ne radi ponovo
            return;
        }

        //pozovi jos jednom check pots!!!!
        checkPots();



        //specijalan slucaj, samo big blind i small blind, ne umanjuj vrednost pota
        boolean isSmallAndBigBlindOnlyInPreflop = isSmallAndBigBlindBetOnlyInPreflop();

        if (!isSmallAndBigBlindOnlyInPreflop){
            limitOrDestroyLastPost();
        }

        for(PotData potData: this.tableGame.getPots()){
            //sad izracunaj komisiju za svaki pot, ako je u preflopu nece je biti
            potData.calculateCommission(isFullJackpot(casinoTable), tableGame.getFlopPerformed(), tableGame.getCardsShown());
        }
    }

    protected boolean isFullJackpot(CasinoTable casinoTable)
    {
       return  casinoTable.getCurrentJackpot().compareTo(BigDecimal.valueOf(casinoTable.getJackpotMax()))>=0;
    }

    protected void checkPotValueForPlayer(PlayerData playerData){
        logger.debug("radim check pot value za igraca " + playerData.getUser().getNickname() + ", round bet amoutn je: " +  playerData.getRoundBetAmount());
        BigDecimal amountLeft = playerData.getRoundBetAmount();
        int potSize = this.tableGame.getPots().size();
        for (int i = 0; i<potSize;i++){
            PotData potData = this.tableGame.getPots().get(i);


            boolean isInThisPot = false;
            for (UUID uuid: potData.getPlayersUuid()){
                if (playerData.getUser().getUuid().equals(uuid)){
                    isInThisPot = true;
                    break;
                }
            }
            if (isInThisPot==false){
                break;
            }


            if(i+1 != potSize){ //ako nije poslednji pot

                if(amountLeft.compareTo(potData.getCurrentBet())  >= 0){ // ima dovoljno da pokrije trenutni pot idi dalje
                   amountLeft =  amountLeft.subtract(potData.getCurrentBet());
                }else {
                    logger.debug("check pot for player :" + playerData.getUser().getNickname() +", nema da pokrije pot koji nije poslednji, napravi split");
                    //nema da pokrije trenutni pot, smanji trenutni pot i ostatak prebaci u sledeci pot
                    BigDecimal valueLeftInPot = amountLeft;
                    amountLeft = BigDecimal.ZERO;
                    // potData.addValue(addedToPotValue);
                    PotData nextPot = this.tableGame.getPots().get(i+1);
                    //IGOR FIX FEB START, OVO JE RAZLIKA ZA KOJU TREBA DA SE UVECA ROUND BET AMOUNT SLEDECEG POTA
                    BigDecimal roundBetAmountDiff = potData.getCurrentBet().subtract(valueLeftInPot);
                    //IGOR FIX FEB END
                    for(int j=0; j<potData.getPlayersUuid().size();j++){
                        for (PlayerData playerInPot: this.tableGame.getPlayers()) {
                            if(playerInPot.getAction()!=PlayerGameActionType.FOLD && playerInPot.getUser().getUuid().equals(potData.getPlayersUuid().get(j))){
                                if(playerInPot.getRoundBetAmount().compareTo(playerData.getRoundBetAmount()) > 0 ){
                                    this.addPlayerToPot(playerInPot,nextPot);
                                    nextPot.addValue( potData.getCurrentBet().subtract(valueLeftInPot));
                                    potData.addValue( valueLeftInPot.subtract( potData.getCurrentBet() ));
                                }
                            }

                        }
                    }
                    potData.setCurrentBet(valueLeftInPot);
                    //IGOR FIX FEB START, uvecaj orund bet amount sledeceg pota
                    nextPot.setCurrentBet(nextPot.getCurrentBet().add(roundBetAmountDiff));
                    //IGOR FIX FEB END

                }

            }else {// ako je poslednji pot
                if(potData.getCurrentBet().compareTo(amountLeft) > 0 ){ // ako nema da pokrije poslednji pot, smanji ga i napravi novi
                    logger.debug("check pot for player :" + playerData.getUser().getNickname() +", nema da pokrije poslednji pot, napravi split");

                    BigDecimal valueLeftInPot =amountLeft;
                    amountLeft = BigDecimal.ZERO;
                    //long valueToMove = potData.getCurrentBet()-valueLeftInPot;
                    this.createNextPot(playerData.getRoundBetAmount(), potData);
                    potData.setCurrentBet(valueLeftInPot);
                }else if(potData.getCurrentBet().compareTo(amountLeft) <0) { //ako mu posle toga jos ostalo onda ga prebaci u naredni pot

                    //ovo je slucaj kada je samo jedan igrac u potu sa vise para, onda samo njega prebacujemo u sledeci.
                    PotData newPot = new PotData();
                    List<UUID> uuids = new ArrayList<>();
                    uuids.add(playerData.getUser().getUuid());
                    newPot.setPlayersUuid(uuids);
                    //razlika koja se prelive u sledeci pot. Ovo je
                    BigDecimal newPotValue = amountLeft.subtract(potData.getCurrentBet());
                    newPot.setValue(newPotValue);
                    newPot.setCurrentBet(newPotValue);
                    logAdvanced("pravim novi pot samo za jednog igraca " + playerData.getUser().getNickname() + ". pot value=currentbet=" + newPotValue);
                    this.tableGame.getPots().add(newPot);
                    amountLeft =  BigDecimal.ZERO;
                }else { // uredu je zadnji pot
                    amountLeft = BigDecimal.ZERO;
                }
            }

            //druga dva uslova su specijala, kada da moze da pravi nove potove kada all in igraci vec imaju sumu na nuli
            if(amountLeft.compareTo(BigDecimal.ZERO) ==0){
               //ako nije all in radi uvek brake
               if (playerData.getAction()!= PlayerGameActionType.ALL_IN )
               {
                   break;
               }
               else {
                   //ako je all-in proveri da li je u ovoj rundi ulozio pare
                   if (playerData.getRoundBetAmount().compareTo(BigDecimal.ZERO) > 0 ) {
                        break;
                   }
                   else {
                        //isao je all in, ali niju ulozio u ovoj rundi, nastavi u sledeci pot, da proveris da li je u sledecom potu current bet vece od nulo
                       //to znaci da treba da napravis novi pot, zato sto ovaj igrac ne moze da ih prati
                       continue;
                   }
               }
            }
        }
    }

    private void addToPotValue(BigDecimal actionValue, PlayerData playerData){
        BigDecimal amountLeft = playerData.getRoundBetAmount();
        BigDecimal betAmount = actionValue;
        int potSize = this.tableGame.getPots().size();
        for (int i = 0; i<potSize;i++){
            PotData potData = this.tableGame.getPots().get(i);
            if(i+1 != potSize){ //ako nije poslednji

                if(amountLeft.compareTo(potData.getCurrentBet())  >= 0){
                    amountLeft = amountLeft.subtract(potData.getCurrentBet());
                }else {
                    if(potData.getCurrentBet().compareTo(betAmount.add(amountLeft))  >  0 ){//user je uradio call koliko je mogao... preseci pot gde treba i gurni sve u sledeci pot bez provere. sledeci pot ima nerasporedjene vrednosti, koje ce se na kraju ispeglati kada dodji na red useri iz tih potova, ili kada dodje konacna provera na kraju
                        BigDecimal addedToPotValue =amountLeft.add(betAmount);
                        //IGOR FIX FEB START, OVO JE RAZLIKA ZA KOJU TREBA DA SE UVECA ROUND BET AMOUNT SLEDECEG POTA
                        BigDecimal roundBetAmountDiff = potData.getCurrentBet().subtract(addedToPotValue);
                        //IGOR FIX FEB END

                        amountLeft = BigDecimal.ZERO;
                        betAmount  = BigDecimal.ZERO;
                        potData.addValue(actionValue); //igor jan 29 bilo je addedToPotValue
                        PotData nextPot = this.tableGame.getPots().get(i+1);

                        for(int j=0; j<potData.getPlayersUuid().size();j++){
                            for (PlayerData playerInPot: this.tableGame.getPlayers()) {
                                if(playerInPot.getAction()!=PlayerGameActionType.FOLD && playerInPot.getUser().getUuid().equals(potData.getPlayersUuid().get(j))){
                                    if(playerInPot.getRoundBetAmount().compareTo(actionValue.add (playerData.getRoundBetAmount())) > 0){ //ako je user u potu betovao vise od tekuceg usera koji radi split pota, prebaci ga u sledeci pot. ako ima manje to znaci da je taj isto radio sa all-in i to sa manjom vrednoscu pa ostaje u tom potu do kraja, ne ide dalje
                                        this.addPlayerToPot(playerInPot,nextPot);
                                        
                                       // nextPot.addValue(potData.getCurrentBet().subtract(addedToPotValue));
                                       // potData.addValue(addedToPotValue.subtract(potData.getCurrentBet()));
                                       //promena jan 29 igor  //feb komentar svi koji su u ovom potu imaju iste sume u prethodnim potovima, tako da su razlike u round betu ok
                                        BigDecimal valueToTransfer = potData.getCurrentBet();
                                        if (playerInPot.getRoundBetAmount().compareTo(valueToTransfer) < 0){ //npr. pot current bet je 150, ima jedan igrac 130 (all-in) a tekcu user hoce da ga spusti na 100. value to transfer ce biti 150 pa ce se dole oduzeti 100 od toga, ali za ako neka ima manje od 150, onda ce valueToTransfer biti 130, pa dole ide razlika 30, svi u ovom potu istaju na 100, u sledecem jedan ima 30 ostali po 50, obavezno sledeci pot treba da ima current bet 50 (uvecan za razliku koju smo preneli)
                                            //ovaj igra nema koliko je current bet, uzmi sve sto ima
                                            valueToTransfer = playerInPot.getRoundBetAmount();
                                        }

                                        nextPot.addValue(valueToTransfer.subtract(addedToPotValue));
                                        potData.addValue(addedToPotValue.subtract(valueToTransfer));

                                    }
                                    break; //promena igor jan 29
                                }

                            }
                        }
                        potData.setCurrentBet(addedToPotValue);

                        //IGOR FIX FEB START, uvecaj orund bet amount sledeceg pota
                        nextPot.setCurrentBet(nextPot.getCurrentBet().add(roundBetAmountDiff));
                        //IGOR FIX FEB END
                    }else {
                        BigDecimal addedToPotValue =potData.getCurrentBet().subtract(amountLeft);
                        betAmount = betAmount.subtract(addedToPotValue);
                        amountLeft = BigDecimal.ZERO;
                        potData.addValue(addedToPotValue);
                        this.addPlayerToPot(playerData,potData);
                    }
                }

            }else {// ako je poslednji
                if(potData.getCurrentBet().compareTo(betAmount.add(amountLeft))  >  0 ){
                    //poslednji pot ali nije izjednacio current bet, pravi novi
                    BigDecimal newCurrentBetValue = amountLeft.add(betAmount);
                    potData.addValue(betAmount);
                    amountLeft = BigDecimal.ZERO;
                    betAmount = BigDecimal.ZERO;
                    this.addPlayerToPot(playerData,potData);
                    // long valueToMove = potData.getCurrentBet()-newCurrentBetValue;

                    this.createNextPot(playerData.getRoundBetAmount().add(actionValue), potData);
                    potData.setCurrentBet(newCurrentBetValue);
                }else {
                    //ovo je normalni slucaj, igrac je uradio call ili raise, dodaj u pot i povecaj current bet ako treba
                    BigDecimal newCurrentBet= betAmount.add(amountLeft).subtract(potData.getCurrentBet());
                    potData.addValue(betAmount);
                    this.addPlayerToPot(playerData,potData);
                    betAmount = BigDecimal.ZERO;
                    amountLeft =BigDecimal.ZERO;
                    potData.setCurrentBet(potData.getCurrentBet().add(newCurrentBet));
                }
            }
            if(amountLeft.compareTo(BigDecimal.ZERO) ==0 && betAmount.compareTo(BigDecimal.ZERO) ==0){
                break;
            }
        }
    }

    //ovo se koristi kada hocemo da uradimo split pota, da deo iz jednog pota prebacimo u novi
    //postoji i slucaj kada samo jedan igrac u potu ima vise para, to se onda manualno radi u checkPotValueForPlayer
    private void createNextPot(BigDecimal minValueInPot, PotData lastPot){ //minValue je kumulativna vrednost prethodnih potova
        logAdvanced( "create next pot, min value in pot: " + minValueInPot + ", last pot value: " + lastPot.getValue() + ", last pot current bet: " + lastPot.getCurrentBet());
        PotData newPot = new PotData();
        newPot.setCurrentBet(BigDecimal.ZERO);

        for(int i=0; i<lastPot.getPlayersUuid().size();i++){
            for (PlayerData playerData: this.tableGame.getPlayers()) {
                if(playerData.getAction()!=PlayerGameActionType.FOLD && playerData.getUser().getUuid().equals(lastPot.getPlayersUuid().get(i))){
                    if(playerData.getRoundBetAmount().compareTo(minValueInPot) > 0){
                        newPot.getPlayersUuid().add(playerData.getUser().getUuid());
                        BigDecimal valueToRemove = playerData.getRoundBetAmount().subtract(minValueInPot);
                       // if(valueToRemove.compareTo(lastPot.getCurrentBet())  >0 ){ // cista provera
                        if(valueToRemove.compareTo(newPot.getCurrentBet())  >0 ){ // cista provera
                           // valueToRemove = lastPot.getCurrentBet();
                            newPot.setCurrentBet(valueToRemove);
                        }
                        newPot.addValue(valueToRemove);
                      //  newPot.setCurrentBet(valueToRemove);
                        lastPot.addValue(valueToRemove.negate());
                    }

                }

            }
        }
        this.tableGame.getPots().add(newPot);
        logAdvanced("new pot value: " + newPot.getValue() + ", current bet: " + newPot.getCurrentBet());
    }

    private void addPlayerToPot(PlayerData playerData, PotData potData){

        boolean found = false;
        for(int i = 0; i<potData.getPlayersUuid().size();i++){
            if(playerData.getUser().getUuid().equals(potData.getPlayersUuid().get(i))){
                found =true;
                break;
            }
        }
        if (!found){
            potData.getPlayersUuid().add(playerData.getUser().getUuid());
        }

    }

    protected boolean foundInPot(PotData potData, UUID playerUuid){
        boolean found = false;
        for(int i = 0; i<potData.getPlayersUuid().size();i++){
            if(playerUuid.equals(potData.getPlayersUuid().get(i))){
                found =true;
                break;
            }
        }

        return found;
    }

    private void checkToBreakTimerOnDoubleDialog(){
        if(this.tableGame.getState() == TableGameStatus.ALL_IN_DIALOG){
            boolean hasAllAsked = true;
            for(PlayerData playerData:this.tableGame.getPlayers()){
                if(!playerData.isAskedForDouble() && playerData.getAction()!=PlayerGameActionType.FOLD){
                    hasAllAsked = false;
                    break;
                }
            }
            if(hasAllAsked && this.stateTimer!=null){
                this.stateTimer.cancel();
                this.stateTimer= null;
                this.setStateAfterDelay(TableGameStatus.SHOWDOWN,100);
            }
        }
    }


    protected void setStateAfterDelay(TableGameStatus status, long delay){
        if(this.stateTimer==null){

            this.stateTimer = new Timer();
            this.stateTimer.schedule(
                    new TimerTask() {
                        @Override
                        public void run() {
                            stateTimer = null;
                            setState(status);
                        }
                    },
                    delay
            );
        }

    }

    protected void checkAndFixAllSeats(){
        if( this.emptySeats.size()+this.tableGame.getPlayers().size() + this.tableGame.getNewPlayers().size() != this.tableGame.getNumOfSeats()){ //Ako je dobro nebi trebao da ulazi ovde
            for(int i =0; i<this.tableGame.getNumOfSeats();i++){
                boolean found = false;
                for (PlayerData playerData: this.tableGame.getPlayers()) {
                    if(playerData.getSeatNumber()==i){
                        found = true;
                        break;
                    }
                }
                if(found){
                    continue;
                }
                for (PlayerData playerData: this.tableGame.getNewPlayers()) {
                    if(playerData.getSeatNumber()==i){
                        found = true;
                        break;
                    }
                }
                for (PlayerData noFundPlayers: this.tableGame.getNoFundsPlayers()) {
                    if(noFundPlayers.getSeatNumber()==i){
                        found = true;
                        break;
                    }
                }
                if(found){
                    continue;
                }
                for (int seat : this.emptySeats) {
                    if(seat == i){
                        found = true;
                        break;
                    }
                }
                if(!found){
                    this.emptySeats.add(i);

                }
            }
        }
        casinoTable.setNrActivePlayers(tableGame.getNumOfSeats()-emptySeats.size());

    }

    protected List<GameResultDTO> generateGameStateData(){
        //this.stateCounter ++;
        if(this.tableGame.getState()==null){
            return null;
        }
        List<GameResultDTO> results = new ArrayList<>();

        for (Card communityCard : this.tableGame.getCommunityCards()) {
            results.add(cardToResult(communityCard, GameResultType.COMMUNITY_CARD));
        }
        for (Card secondCommunityCard : this.tableGame.getSecondCommunityCards()) {
            results.add(cardToResult(secondCommunityCard, GameResultType.SECOND_COMMUNITY_CARD));
        }
        results.add(new GameResultDTO(GameResultType.GAME_STATE, tableGame.getState().toString()));
        results.add(new GameResultDTO(GameResultType.GAME_STATE_START_TIME, String.valueOf(tableGame.getStartStateTime())));

        if(this.tableGame.getState() == TableGameStatus.ALL_IN_DIALOG || this.tableGame.getState() == TableGameStatus.SHOWDOWN){

            long timeLeft = 0;
            if(this.tableGame.getStateExpectedDuration()>0){
                long currentTime = new Date().getTime();
                timeLeft = tableGame.getStartStateTime()+tableGame.getStateExpectedDuration() - currentTime;

            }
            results.add(new GameResultDTO(GameResultType.GAME_STATE_TIME_LEFT, String.valueOf(timeLeft)));
        }

        if(this.tableGame.getPots() !=null && this.tableGame.getPots().size() >0){
            BigDecimal totalPotValue= BigDecimal.ZERO;
            BigDecimal totalCommission = BigDecimal.ZERO;
            BigDecimal totalAmountForCommission = BigDecimal.ZERO;
            for(int i = 0; i< this.tableGame.getPots().size(); i++){
                PotData potData = this.tableGame.getPots().get(i);

                totalPotValue = totalPotValue.add(potData.getValue());
                if (potData.getPlayersUuid().size() != 1) {
                    totalCommission =  totalCommission.add(potData.getCommission());
                    totalAmountForCommission = totalAmountForCommission.add(potData.getAmountForCommission());

                }

                results.add(this.potToResult(potData, i,GameResultType.POT_VALUE));

//                if(this.tableGame.getState() == TableGameStatus.SHOW_WINNERS || this.tableGame.getState() == TableGameStatus.END_GAME){
//                    results.add(new GameResultDTO(GameResultType.POT_VALUE, Long.toString(potData.getValue()-potData.getCommission())));
//                }else {
//                    results.add(new GameResultDTO(GameResultType.POT_VALUE, Long.toString(potData.getValue())));
//                }

            }
            this.tableGame.setAmountForCommission(totalAmountForCommission);
            if(this.tableGame.getState() == TableGameStatus.SHOW_WINNERS || this.tableGame.getState() == TableGameStatus.END_GAME){ //TODO: treba da se obrise TOTAL_POT_VALUE
                results.add(new GameResultDTO(GameResultType.TOTAL_POT_VALUE, totalPotValue.subtract(totalCommission).toString()  ));
            }else {
                results.add(new GameResultDTO(GameResultType.TOTAL_POT_VALUE, totalPotValue.toString() ));
            }

        }
        if(this.tableGame.getRoundPot() !=null ){
            results.add(new GameResultDTO(GameResultType.ROUND_POT_VALUE, this.tableGame.getRoundPot().toString()));
        }


        for (PlayerData player : this.tableGame.getPlayers()) {

            //igor dodajemo u showdowa stanju karte svih igraca
            if ( (this.tableGame.getState() == TableGameStatus.SHOWDOWN || this.tableGame.getState() == TableGameStatus.SHOW_WINNERS) && this.numOfPlayersInGame() >= 2) {

                //ako nije uradio fold
                if (player.getAction()!=null && player.getAction()== PlayerGameActionType.FOLD){
                    //ko je uradio fold nemoj da saljes karte
                    //fix januar 15 2021
                    results.add(playerToResult(player, GameResultType.PLAYER_DATA));
                }
                else {
                    results.add(playerPublicHandToResult(player, GameResultType.PLAYER_DATA));
                }


            } else {
                results.add(playerToResult(player, GameResultType.PLAYER_DATA));
            }
        }
        for (PlayerData newPlayer : this.tableGame.getNewPlayers()) {
            results.add(playerToResult(newPlayer, GameResultType.JOINED_PLAYER_DATA));
        }
        List<ReserveSeat> reservedSeatsforRemove = new ArrayList<>();
        for(ReserveSeat reserveSeat: this.reserveSeats){
            PlayerData fakePlayer = new PlayerData(reserveSeat.getSeatNum(), new UserData(reserveSeat.getUser(),  null));
            boolean found = false;
            for (PlayerData playerData: this.tableGame.getPlayers()){
                if (playerData.getUser().getUuid().equals(fakePlayer.getUser().getUuid())){
                    found = true;
                    reservedSeatsforRemove.add(reserveSeat);
                    break;
                }
            }
            if (!found) {
                results.add(playerToResult(fakePlayer, GameResultType.JOINED_PLAYER_DATA));
            }
        }

        for (ReserveSeat seatForRemove: reservedSeatsforRemove){
            this.reserveSeats.remove(seatForRemove);
        }


        for (PlayerData playerLeft: this.tableGame.getPlayersToLeave()){
            results.add(playerToResult(playerLeft, GameResultType.LEFT_PLAYER_DATA));
        }

        for (PlayerData noFundsPlayer : this.tableGame.getNoFundsPlayers()) {
            results.add(playerToResult(noFundsPlayer, GameResultType.NO_FUNDS_PLAYER_DATA));
        }

        if(this.tableGame.getState() == TableGameStatus.PREFLOP || this.tableGame.getState() == TableGameStatus.FLOP || this.tableGame.getState() == TableGameStatus.TURN || this.tableGame.getState() == TableGameStatus.RIVER){
            long timePassed =  new Date().getTime() - playerTurnStartTime;


            long timeLeft = getPlayerActionTime() - timePassed;


            ArrayList<PlayerGameActionType> actionTypes = new ArrayList<>();
            actionTypes.add(PlayerGameActionType.FOLD);

            if (tableGame.getCurrentActivePlayerIndex()!=null && tableGame.getCurrentActivePlayerIndex()<this.tableGame.getPlayers().size()) {
                PlayerData currentPlayerData =this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex());
                BigDecimal callAmount = this.calculateCallAmount(currentPlayerData);

                //   if(this.numOfPlayersThatCanPlay()>1 && this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getUser().getAmount()>= callAmount + 1){   PROVERI!!!! IGOR!!!
                if(this.numOfPlayersThatCanPlay()>1 && currentPlayerData.getUser().getAmount().compareTo(callAmount) > 0){// ako ima ko da uradi call i ima para da radi raise/all in

                    if(currentPlayerData.isHasPlayed()){//ako je uradio neku akciju
                        if(callAmount.compareTo(currentPlayerData.getRoundBetAmount())>=0){//da li je treba da pokrije vrednost koliko je vec ulazio(nego je radio duplo veci raise)
                            //stari kod za proveru novca za raise ili all in
                            if(currentPlayerData.getUser().getAmount().compareTo(callAmount.add(this.minRaiseValue))  >=  0){
                                actionTypes.add(PlayerGameActionType.RAISE);
                            }else {
                                actionTypes.add(PlayerGameActionType.ALL_IN);
                            }
                        }else if(callAmount.compareTo(BigDecimal.ZERO)>0) { // ako je neko drugi radio all in
                            if(currentPlayerData.getUser().getAmount().compareTo(callAmount.add(this.minRaiseValue))  <  0){
                                actionTypes.add(PlayerGameActionType.ALL_IN);
                            }
                        }
                    }else {
                        if(currentPlayerData.getUser().getAmount().compareTo(callAmount.add(this.minRaiseValue))  >=  0){
                            actionTypes.add(PlayerGameActionType.RAISE);
                        }else {
                            actionTypes.add(PlayerGameActionType.ALL_IN);
                        }
                    }


                }
                if (callAmount.compareTo(BigDecimal.ZERO) == 0) {
                    actionTypes.add(PlayerGameActionType.CHECK);
                } else {
                    actionTypes.add(PlayerGameActionType.CALL);
                }
            }
            results.add(new GameResultDTO(GameResultType.ACTIVE_PLAYER_ACTIONS, actionTypes.toString()));


           // logger.debug("ACTIVE PLAYER ACTIONS: " + actionTypes.toString());
            results.add(new GameResultDTO(GameResultType.ACTIVE_PLAYER_TIME_LEFT, Long.toString(timeLeft)));
            results.add(new GameResultDTO(GameResultType.TOTAL_PLAYER_MOVE_TIME, Long.toString(getPlayerActionTime())));
            results.add(new GameResultDTO(GameResultType.MIN_RAISE_VALUE, String.valueOf(this.minRaiseValue)));
        }

        return results;

    }


    //a)ako jedan igrac u poslednjem potu ima vise para od drugih
    //vrati mu razliku, smanji mu amount for commission, smanji vrednost pota i vrednost current bet pota
    //b)ako je samo jedan igrac u potu, vrati mu sve pare, smanji mu amount for commission i unisti pot.
    //radi ovo pre izracunavanje komisije
    private void limitOrDestroyLastPost(){

        logger.debug("inside limitOrDestroyLastPost, getPotsLimitedAndCommissionCalculated: " + this.tableGame.getPotsLimitedAndCommissionCalculated());
        if (this.tableGame.getPotsLimitedAndCommissionCalculated() == true){
            //ovo je vec uradjeno, verovatno u Showdown, ne radi ponovo
            return;
        }

        //stavi sad da je izracunato, treba da ide dole ali nema veze!!!!
        this.tableGame.setPotsLimitedAndCommissionCalculated(true);

        PotData potData = this.tableGame.getPots().get(this.tableGame.getPots().size()-1);

        if (potData.getPlayersUuid().size() != 1) {
            BigDecimal maxBet = BigDecimal.ZERO;
            PlayerData maxBetPlayer = null;
            for(PlayerData playerData:this.tableGame.getPlayers()){ // pronadji ko je najvise ulozio
                if(playerData.getBetAmount().compareTo(maxBet) > 0){
                    maxBet = playerData.getBetAmount();
                    maxBetPlayer = playerData;
                }
            }
            int numPlayersCompeting = 0;
            BigDecimal secondMaxBet= BigDecimal.ZERO;
            for(UUID uuid: potData.getPlayersUuid()){
                for(PlayerData playerData:this.tableGame.getPlayers()){
                    if(playerData.getUser().getUuid().equals(uuid)){
                        if(playerData.getBetAmount().compareTo(maxBet)  == 0){ //ako je on jedan od koji su najvise ulozili
                            numPlayersCompeting++;
                        }else if(playerData.getBetAmount().compareTo(secondMaxBet) >0){ // ako je uradio fold
                            secondMaxBet = playerData.getBetAmount();
                        }
                        break;
                    }
                }
            }
            if(numPlayersCompeting==1){
                // ako se je samo jedan sa vise para i ostali su uradili fold
                //nadji razliku za koliko je uradio raise

                //igor quick and dirty 4 jan 2021
                //smanji vrednost tog pota

                BigDecimal newPotValue = potData.getValue().subtract(maxBet.subtract(secondMaxBet));
                //mozda ne treba ovaj uslov ali da budemo sigurni!!!!
                if (newPotValue.compareTo(BigDecimal.ZERO)>0) {

                    BigDecimal differentToReturn = maxBet.subtract(secondMaxBet);
                    maxBetPlayer.getUser().addAmount(differentToReturn);
                    potData.setValue(newPotValue);
                    potData.setCurrentBet(potData.getCurrentBet().subtract(differentToReturn));//smanji round bet amount za pot



                    //novo feb 2020, ovo ce checkPOts da odradi
                    //potData.calculateCommission(isFullJackpot(casinoTable));

                    maxBetPlayer.setAmountForCommission(maxBetPlayer.getBetAmount().subtract(differentToReturn));

                   // nikako ne raditi maxBetPlayer.setRoundBetAmountBeforeLimit(maxBetPlayer.getRoundBetAmount());
                   /// maxBetPlayer.setRoundBetAmount(maxBetPlayer.getBetAmount().subtract(differentToReturn));

                    //  potData.setAmountForCommission(potData.getValue().subtract(maxBet.subtract(secondMaxBet)));
                    //potData.setAmountForCommission(potData.getValue());
                    logAdvanced("limit pot jedan igrac ima vise od ostalih: " + maxBetPlayer.getUser().getNickname() + ", max bet: " + maxBet + ", second max bet: " + secondMaxBet);
                }
            }

        }
        else if (potData.getPlayersUuid().size() == 1){
            logger.debug("limit pot samo jedan igrac ostao u potu!");
            //samo je jedan igrac u potu.
            //vrati mu pare i unisti pot
            for(UUID uuid: potData.getPlayersUuid()) {
                for (PlayerData playerData : this.tableGame.getPlayers()) {
                    //nadji igraca po uuidu i njemu vrati pare!!!
                    if (playerData.getUser().getUuid().equals(uuid)) {
                        //vrati mu pare
                        logger.debug("vracam " + potData.getValue() + " igracu " + playerData.getUser().getNickname());
                        playerData.getUser().addAmount(potData.getValue());

                        //smanji mu amount for commission
                        playerData.setAmountForCommission(playerData.getBetAmount().subtract(potData.getValue()));
                        if (playerData.getAmountForCommission().compareTo(BigDecimal.ZERO) < 0) {
                            logger.error("ERROR Amount for commission manje od nule, ne sme da se desi, postavljam na nulu");
                            playerData.setAmountForCommission(BigDecimal.ZERO);
                        }

                        //NIKAKO NE RADITI smanji mu vrednost round bet amounta, da se ne bi ovo ponovo pozvalo ali ostavi podatak u drugom polju
                        //playerData.setRoundBetAmountBeforeLimit(playerData.getRoundBetAmount());
                        //playerData.setRoundBetAmount(playerData.getRoundBetAmount().subtract(potData.getValue()));

                        //izbaci pot
                        this.tableGame.getPots().remove(potData);
                        break;
                    }
                }
            }
        }
    }
    private void calculateLastPotCommission(){
//        PotData potData = this.tableGame.getPots().get(this.tableGame.getPots().size()-1);
//        UUID singleRaisePlayerUUID = null;
//        if (potData.getPlayersUuid().size() != 1) {
//            BigDecimal maxBet = BigDecimal.ZERO;
//            PlayerData maxBetPlayer = null;
//            for(PlayerData playerData:this.tableGame.getPlayers()){ // pronadji ko je najvise ulozio
//                if(playerData.getBetAmount().compareTo(maxBet) > 0){
//                    maxBet = playerData.getBetAmount();
//                    maxBetPlayer = playerData;
//                }
//            }
//            int numPlayersCompeting = 0;
//            BigDecimal secondMaxBet= BigDecimal.ZERO;
//            for(UUID uuid: potData.getPlayersUuid()){
//                for(PlayerData playerData:this.tableGame.getPlayers()){
//                    if(playerData.getUser().getUuid().equals(uuid)){
//                        if(playerData.getBetAmount().compareTo(maxBet)  == 0){ //ako je on jedan od koji su najvise ulozili
//                            numPlayersCompeting++;
//                        }else if(playerData.getBetAmount().compareTo(secondMaxBet) >0){ // ako je uradio fold
//                            secondMaxBet = playerData.getBetAmount();
//                        }
//                        break;
//                    }
//                }
//            }
//            if(numPlayersCompeting==1){
//                // ako se je samo jedan sa vise para i ostali su uradili fold
//                //nadji razliku za koliko je uradio raise
//
//               //prebaceno dole, kada izracuna novu vrednost pota
//               // potData.setCommission((potData.getValue().subtract((maxBet.subtract(secondMaxBet)))).multiply(PotData.TOTAL_COMMISSION_RATE),isFullJackpot(casinoTable));
//
//               //igor quick and dirty 4 jan 2021
//                //smanji vrednost tog pota
//
//
//
//                BigDecimal newPotValue = potData.getValue().subtract(maxBet.subtract(secondMaxBet));
//                //mozda ne treba ovaj uslov ali da budemo sigurni!!!!
//                if (newPotValue.compareTo(BigDecimal.ZERO)>0) {
//
//
//                    BigDecimal differentToReturn = maxBet.subtract(secondMaxBet);
//                    maxBetPlayer.getUser().addAmount(differentToReturn);
//                    potData.setValue(newPotValue);
//                    potData.setCurrentBet(potData.getCurrentBet().subtract(differentToReturn));//smanji round bet amount za pot
//
//                }
//
//                //novo feb 2020
//                potData.calculateCommission(isFullJackpot(casinoTable));
//
//                maxBetPlayer.setAmountForCommission(maxBetPlayer.getBetAmount().subtract((maxBet.subtract(secondMaxBet))));
//              //  potData.setAmountForCommission(potData.getValue().subtract(maxBet.subtract(secondMaxBet)));
//                potData.setAmountForCommission(potData.getValue());
//
//            }
//
//        }
//        else if (potData.getPlayersUuid().size() == 1){
//            logger.debug("samo jedan igrac ostao u potu!");
//            //samo je jedan igrac u potu.
//            //vrati mu pare i unisti pot
//            for(UUID uuid: potData.getPlayersUuid()) {
//                for (PlayerData playerData : this.tableGame.getPlayers()) {
//                    //vrati mu pare
//                    logger.debug("vracam " + potData.getValue() + " igracu " + playerData.getUser().getNickname());
//                    playerData.getUser().addAmount(potData.getValue());
//
//                    //izbaci pot
//                    this.tableGame.getPots().remove(potData);
//                    break;
//                }
//            }
//        }
    }


    //specijalan slucaj, samo su small i big blind u potu, ne racunaj komisiju i ne umanjuj pot
    private boolean isSmallAndBigBlindBetOnlyInPreflop()
    {
        //if (this.tableGame.getState()==TableGameStatus.PREFLOP){
        if (this.tableGame.getFlopPerformed() == false){
            try {
                if (this.tableGame.getPots().size() == 1){
                    BigDecimal potValue = this.tableGame.getPots().get(0).getValue();
                    BigDecimal blindsValue = BigDecimal.valueOf(tableGame.getSmallBlind() + tableGame.getBigBlind());
                    if (potValue.compareTo(blindsValue) == 0)
                    {
                        logger.debug("Specijalan slucaj samo big i small blind na stolu. Ne smanjuj vrednost pota");
                        return true;
                    }

                }
            }
            catch (Exception ex){
                logger.error("Error calculating pot value in preflop");
                return false;
            }
        }
        return false;
    }

    //igor quick fix 4 jan 2021 to reduce pot value if noone follows last raise
    //cela metoda je quick fix
    private void calculateLastPotCommissionInPreflop(){
       // PotData potData = this.tableGame.getPots().get(this.tableGame.getPots().size()-1);

        try {
            if (this.tableGame.getPots().size() == 1){
                BigDecimal potValue = this.tableGame.getPots().get(0).getValue();
                BigDecimal blindsValue = BigDecimal.valueOf(tableGame.getSmallBlind() + tableGame.getBigBlind());
                if (potValue.compareTo(blindsValue) == 0)
                {
                    logger.debug("Specijalan slucaj samo big i small blind na stolu. Ne smanjuj vrednost pota");
                    return;
                }

            }
        }
        catch (Exception ex){
            logger.error("Error calcucating pot value in preflop");
        }

//        if (potData.getPlayersUuid().size() != 1) {
//            BigDecimal maxBet = BigDecimal.ZERO;
//            PlayerData maxBetPlayer = null;
//            for(PlayerData playerData:this.tableGame.getPlayers()){ // pronadji ko je najvise ulozio
//                if(playerData.getBetAmount().compareTo(maxBet) > 0){
//                    maxBet = playerData.getBetAmount();
//                    maxBetPlayer = playerData;
//                }
//            }
//            int numPlayersCompeting = 0;
//            BigDecimal secondMaxBet= BigDecimal.ZERO;
//            for(UUID uuid: potData.getPlayersUuid()){
//                for(PlayerData playerData:this.tableGame.getPlayers()){
//                    if(playerData.getUser().getUuid().equals(uuid)){
//                        if(playerData.getBetAmount().compareTo(maxBet)  == 0){ //ako je on jedan od koji su najvise ulozili
//                            numPlayersCompeting++;
//                        }else if(playerData.getBetAmount().compareTo(secondMaxBet) >0){ // ako je uradio fold
//                            secondMaxBet = playerData.getBetAmount();
//                        }
//                        break;
//                    }
//                }
//            }
//            if(numPlayersCompeting==1){
//
//                //igor quick and dirty 4 jan 2021
//                //smanji vrednost tog pota
//                BigDecimal newPotValue = potData.getValue().subtract(maxBet.subtract(secondMaxBet));
//                if (newPotValue.compareTo(BigDecimal.ZERO)>0) {
//
//                    BigDecimal differentToReturn = maxBet.subtract(secondMaxBet);
//                    maxBetPlayer.getUser().addAmount(differentToReturn);
//                    potData.setValue(newPotValue);
//
//                }
//               // potData.setValue(newPotValue);
//
//            }
//
//        }
    }


    protected BigDecimal calculateCallAmount(PlayerData playerData){

        //IGOR FIX FEB Call amount e sada gleda u odnosu na druge igrace, ne u odnosu na potove, jer nismo sigurni da su potovi u dobrom stanju
        BigDecimal maxRoundBetAmount = BigDecimal.ZERO;
        for (PlayerData other: this.tableGame.getPlayers()){
            if (other.getUser().getUuid().equals(playerData.getUser().getUuid())==false){
                if (other.getRoundBetAmount().compareTo(maxRoundBetAmount)>0){
                    maxRoundBetAmount = other.getRoundBetAmount();
                }
            }
        }
        if (maxRoundBetAmount.compareTo(playerData.getRoundBetAmount())>0){
            //vrati razliki da stigne postojeceg
            return maxRoundBetAmount.subtract(playerData.getRoundBetAmount());
        }
        else {
            return BigDecimal.ZERO;//ovo ne sme da se desi ako raci call akciju iz igrice!!!!
        }
        //IGOR FIX END, OBRISI OVO DOLE

//   STARO RESENJE START
//        BigDecimal callAmount = BigDecimal.ZERO;
//        for (PotData potData: this.tableGame.getPots()) {
//            callAmount = callAmount.add(potData.getCurrentBet());
//        }
//        callAmount = callAmount.subtract(playerData.getRoundBetAmount());
//        return callAmount;
//   STARO RESENJE END
    }

    protected void publishState() {

        // System.out.println("Current state to publish: " + this.gameState);
        List<GameResultDTO> results = this.generateGameStateData();
        this.publishData(results);
    }

    protected void publishData(List<GameResultDTO> data) {

        if (this.tableGame.getState() != TableGameStatus.WAITING_FOR_PLAYERS && this.tableGame.getState() != TableGameStatus.END_GAME) {
            this.saveTableGame();
       }
        //System.out.println("Current data to publish: " + this.tableGame.getState());
        this.tableGame.setStateCounter(this.tableGame.getStateCounter()+1);
        data.add(new GameResultDTO(GameResultType.GAME_STATE_COUNTER, this.tableGame.getStateCounter().toString()));
       // TableGameActionResultDTO result = new TableGameActionResultDTO(this.tableGameUuid,casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
         //       this.tableGame.getBigBlind(),this.tableGame.getTableType(), this.casinoTable.getCurrentJackpot());



        TableGameActionResultDTO result = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

        result.setGameResults(data);

        writeToConsole();
        //this.template.convertAndSend(this.gameTableChannel + "/events", result);
        sendWithDelayToEvents(result);
    }

    protected void publishStateOnUserUuid(String uuid, PlayerSignalType type) {


      //  TableGameActionResultDTO result = new TableGameActionResultDTO(this.tableGameUuid,casinoTable.getActionUuid(), casinoTable.getName(), this.tableGame.getGame().getId(), this.tableGame.getSmallBlind(),
        //        this.tableGame.getBigBlind(),this.tableGame.getTableType(), this.casinoTable.getCurrentJackpot());


        TableGameActionResultDTO result = new TableGameActionResultDTO(this.casinoTable, this.tableGameUuid);

        List<GameResultDTO> data = this.generateGameStateData();
        data.add(new GameResultDTO(GameResultType.MY_ACTION_STATE,type.toString()));
        result.setGameResults(data);

        sendWithDelayToUserUuid(result, uuid);
    }

    @Async
    private void sendWithDelayToUserUuid(Object result, String uuid)  {
        try {
            Thread.sleep(50);
        }  catch (Exception ex){}

        this.template.convertAndSendToUser(uuid,"/queue/personal",result);
    }

    @Async
    private void sendWithDelayToEvents(Object result)  {

        try {
            Thread.sleep(50);
        }  catch (Exception ex){}
        this.template.convertAndSend(this.gameTableChannel + "/events", result);
    }

    @Async
    private void sendWithDelayToChat(Object message)  {

        try {
            Thread.sleep(50);
        }  catch (Exception ex){}
        this.template.convertAndSend(this.gameTableChannel + "/chat", message);
    }


    protected void addMessage(ActionInternalDTO message) {
        gameLock.lock();
        try {
            this.tableGame.addAction(message);
            if (message.isPublic()) {
                this.publishMessage(ChatMessageDTO.fromActionInternal(message));
            }
        }
        catch (Exception ex){
            logger.error("cannot add message", ex);
        }
        finally {
            gameLock.unlock();
        }
    }

    protected void publishMessage(ChatMessageDTO message){
        sendWithDelayToChat(message);
    }

    protected void cleanPrevActiveFlag(){
        for (PlayerData player:this.tableGame.getPlayers()) {
            player.setPrevActivePlayer(false);
        }
    }

    protected void foundFirstActivePlayer(){
        this.cleanPrevActiveFlag();
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(false);
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setPrevActivePlayer(true);
        this.setIndexOnFirstAfterDealer();
        while (this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction() == PlayerGameActionType.FOLD || this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).getAction()== PlayerGameActionType.ALL_IN){

            this.tableGame.setCurrentActivePlayerIndex((this.tableGame.getCurrentActivePlayerIndex()+1)%this.tableGame.getPlayers().size());
        }
        this.tableGame.getPlayers().get(this.tableGame.getCurrentActivePlayerIndex()).setActivePlayer(true);
        logger.debug("found first active player YOU TURN SALJEM ZA STATE: " + tableGame.getState());
    }

    protected void setIndexOnFirstAfterDealer(){

        int index = -1;

        for (int i = 0; i<this.tableGame.getPlayers().size();i++){
            if(this.tableGame.getPlayers().get(i).isDealer()){
                index = i;
                break;
            }
        }
        if(index>-1){
            this.tableGame.setCurrentActivePlayerIndex( (index+1)%this.tableGame.getPlayers().size());//promadji ko je trenutni aktivan igrac

        }else {
            int nextPlayerIndex = 0;
            for(int i = 0;i<this.tableGame.getPlayers().size();i++){
                PlayerData playerData = this.tableGame.getPlayers().get(i);
                if(playerData.getSeatNumber()>this.tableGame.getLastDealerSeatNum()){
                    nextPlayerIndex = i;
                    break;
                }
            }
            this.tableGame.setCurrentActivePlayerIndex( nextPlayerIndex);

        }
    }

    protected int numOfPlayersInGame(){
        int num = 0;
        for (PlayerData playerData : this.tableGame.getPlayers()) {
            if(playerData.getAction()!=PlayerGameActionType.FOLD){
                num++;
            }
        }
        return num;
    }

    //samo za pineapple, ako igrac radi leave u flopu, a preostali igraci su radili all-in, igra bi presla u showdawd dok jos imaju po tri karte
    protected abstract int numOfPlayersThatCanPlayOrDiscard();

    protected int numOfPlayersThatCanPlay(){
        int num = 0;
        for (PlayerData playerData : this.tableGame.getPlayers()) {
            if(playerData.getAction()!=PlayerGameActionType.FOLD && playerData.getAction()!=PlayerGameActionType.ALL_IN){
                num++;
            }
        }
        return num;
    }

    protected int indexOfRole(PlayerGameRole playerGameRole){
        int index = 0;

        for (int i = 0; i<this.tableGame.getPlayers().size();i++){
            if(this.tableGame.getPlayers().get(i).getRole() == playerGameRole){
                index = i;//this.players.get(i).getSeatNumber();
                break;
            }
        }
        return index;
    }

    protected boolean isGameInDoubleAllIn(){
        boolean result = true;
        for(PlayerData playerData:this.tableGame.getPlayers()){
            if(!playerData.isDoubleAllIn() && playerData.getAction()!=PlayerGameActionType.FOLD){
                result = false;
                break;
            }
        }
        return result;
    }

    private GameResultDTO cardToResult(Card card, GameResultType type) {
        GameResultDTO gameResultDTO = new GameResultDTO();
        gameResultDTO.setValue(card.getId().toString());
        gameResultDTO.setType(type);
        return gameResultDTO;

    }

    private GameResultDTO potToResult(PotData potData, int potIndex, GameResultType type){
        GameResultDTO gameResultDTO = new GameResultDTO();
        try {
            ObjectMapper mapper = new ObjectMapper();
            String result = mapper.writeValueAsString(new PotDTO(potData, potIndex));
            gameResultDTO.setValue(result);

        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting data to json", ex);
        }
        gameResultDTO.setType(type);
        return gameResultDTO;
    }

    private GameResultDTO playerToResult(PlayerData player, GameResultType type) {
        GameResultDTO gameResultDTO = new GameResultDTO();
        try {
            ObjectMapper mapper = new ObjectMapper();
            String result = mapper.writeValueAsString(new PlayerDTO(player, false));
            gameResultDTO.setValue(result);

        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting data to json", ex);
        }

        gameResultDTO.setType(type);
        return gameResultDTO;

    }

    private GameResultDTO playerPublicHandToResult (PlayerData player, GameResultType type){
        GameResultDTO gameResultDTO = new GameResultDTO();
        try {
            ObjectMapper mapper = new ObjectMapper();
            String result = mapper.writeValueAsString(new PlayerPublicHandDTO(player));
            gameResultDTO.setValue(result);

        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting data to json", ex);
        }

        gameResultDTO.setType(type);
        return gameResultDTO;
    }

    protected GameResultDTO winningDataToResult(WinnerData winnerData, int potIndex, GameResultType type) {
        GameResultDTO gameResultDTO = new GameResultDTO();
        try {
            ObjectMapper mapper = new ObjectMapper();
            String result = mapper.writeValueAsString(new WinnerDTO(winnerData, potIndex));
            gameResultDTO.setValue(result);

        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting data to json", ex);
        }

        gameResultDTO.setType(type);
        return gameResultDTO;

    }

    protected GameResultDTO jackpotDataToResult(PlayerData winner, GameResultType type) {
        GameResultDTO gameResultDTO = new GameResultDTO();
        try {
            ObjectMapper mapper = new ObjectMapper();
            String result = mapper.writeValueAsString(new JackpotWinnerDTO(winner,this.casinoTable.getCurrentJackpot()));
            gameResultDTO.setValue(result);

        } catch (Exception ex) {
            throw new InternalServerErrorException("Error in converting data to json", ex);
        }

        gameResultDTO.setType(type);
        return gameResultDTO;

    }

    private void writeToConsole() {

        if (1==1) return;
        if (1==1) return;
        logger.info("\n");
        logger.info("******* TABLE ID: " + casinoTable.getId() + ", UUID: " + casinoTable.getUuid().substring(0,8) + " *****");
        logger.info("game status: " + tableGame.getState());
        logger.info(", game counter: " +this.tableGame.getStateCounter().toString());
//        if(this.tableGame.getCommunityCards().size()>0){
//            logger.info("Community cards: " + tableGame.getCommunityCards().stream().map(Object::toString).collect(Collectors.joining(",")));
//        }
//
//        if(this.tableGame.getPots() !=null && this.tableGame.getPots().size() >0){
//            long mainPot = this.tableGame.getPots().get(0).getValue();
//            logger.info("Main Pot: " + mainPot);
//        }

//        if(this.tableGame.getRoundPot() !=null && this.tableGame.getRoundPot() >0){
//            logger.info("Pot Value shown on screen: " + this.tableGame.getRoundPot());
//        }

//        if(this.tableGame.getPlayers().size()==0){
//            logger.info("No players at table");
//        }else {
//            for(int i = 0; i<this.tableGame.getPlayers().size(); i++){
//                PlayerData currentPlayer = this.tableGame.getPlayers().get(i);
//                String cardsString = "";
//                if (currentPlayer.getHand().size()>0){
//                    cardsString = ", cards: " + currentPlayer.getHand().stream().map(Object::toString).collect(Collectors.joining(","));
//                }
//
//                logger.info("Player " +i+ ". login: " + currentPlayer.getUser().getLogin()  + cardsString + ", isPrev: "+ currentPlayer.isPrevActivePlayer()+ " action: "  + currentPlayer.getAction()  + ", isActive: " + currentPlayer.isActivePlayer() + ", seat number: " + currentPlayer.getSeatNumber()  + " bet amount: " + currentPlayer.getRoundBetAmount() + " amount left: "+ currentPlayer.getUser().getAmount() + " is dealer " + currentPlayer.isDealer()  );
//
//
//
//            }
//        }

        logger.info("***********************");
    }





    private void saveTableGame(){
        try {

           // this.tableGame.setPlayersActions(savedInternalActions);

            TableGameMapper mapper = new TableGameMapper();

            TableGame tableGameToDb = mapper.toEntity(this.tableGame);

            //sacuvaj igru u bazi i postavi game id, da bi sledeci put radili update
            TableGame tableGameFromDb =  tableGameRepository.save(tableGameToDb);

            if (this.tableGame.getId()==null || this.tableGame.getId()==0)
            {
                this.tableGame.setId(tableGameFromDb.getId());
            }

            PlayerActionMapper playerActionMapper = new PlayerActionMapper();
//<<<<<<< HEAD
 //           for(ActionInternalDTO actionInternalDTO: this.tableGame.getAllPlayersActions()){
//=======
//>>>>>>> release2





            logger.debug("krecem da cuvam akcije u bazi, ukupno: " + this.tableGame.getAllPlayersActions().size());
            int i = 0;
            Iterator<ActionInternalDTO> iteratorActions = this.tableGame.getAllPlayersActions().iterator();
//            while (iteratorActions.hasNext()) {
//
//                ActionInternalDTO actionInternalDTO = iteratorActions.next();
//                PlayerAction actionForSave = playerActionMapper.toEntity(actionInternalDTO, tableGameFromDb);
//                PlayerAction actionFromDb = playerActionRepository.save(actionForSave);
//                actionInternalDTO.setId(actionFromDb.getId().intValue());
//                logger.debug("sacuvao akciju " + i);
//                i++;
//
//            }

           // logger.debug("krecem da cuvam akcije, ukupno ih ima: " + this.tableGame.getPlayersActions().size());
            List<PlayerAction> actionsForSave = new ArrayList<>();
            //Iterator<ActionInternalDTO> iteratorActions = this.tableGame.getPlayersActions().iterator();
            while (iteratorActions.hasNext()) {
                ActionInternalDTO actionInternalDTO = iteratorActions.next();
                actionsForSave.add(playerActionMapper.toEntity(actionInternalDTO, tableGameFromDb));
            }

            List<PlayerAction> actionsFromDb = playerActionRepository.saveAll(actionsForSave);
            for (ActionInternalDTO actionInternal: this.tableGame.getAllPlayersActions()) {
                if (actionInternal.getId()!=null && actionInternal.getId()>0){
                    continue;
                }
                for (PlayerAction actionFromDb : actionsFromDb) {
                    if (actionFromDb.getActionUuid().equals(actionInternal.getActionUuid())) {
                       // logger.debug("dodajem akciji id iz baze: " + actionFromDb.getId());
                        actionInternal.setId(actionFromDb.getId().intValue());
                        break;
                    }
                }
            }
           // logger.debug("sacuvao sve akcije ");


//            for(ActionInternalDTO actionInternalDTO: this.tableGame.getPlayersActions()){
//
//                PlayerAction actionForSave = playerActionMapper.toEntity(actionInternalDTO, tableGameFromDb);
//                PlayerAction actionFromDb = playerActionRepository.save(actionForSave);
//
//                actionInternalDTO.setId(actionFromDb.getId().intValue());
//            }

            // List<ActionInternalDTO> newSavedInternalActions = playerActionMapper.toDto(playerActionsFromDb);
            // savedInternalActions.addAll(newSavedInternalActions);


//            List<ActionInternalDTO> toSaveInternalActions = new ArrayList<>();
//            List<ActionInternalDTO> savedInternalActions = new ArrayList<>();
//
//            for(ActionInternalDTO actionInternalDTO: this.tableGame.getPlayersActions()){
//
//
//
//                if(actionInternalDTO.getId()==null){
//                    toSaveInternalActions.add(actionInternalDTO);
//                }else {
//                    savedInternalActions.add(actionInternalDTO);
//                }
//            }
//
//            PlayerActionMapper playerActionMapper = new PlayerActionMapper();
//            List<PlayerAction> toSaveActions = playerActionMapper.toEntity(toSaveInternalActions);
//
//            List<PlayerAction> playerActionsFromDb = playerActionRepository.saveAll(toSaveActions);
//            // List<ActionInternalDTO> newSavedInternalActions = playerActionMapper.toDto(playerActionsFromDb);
//            // savedInternalActions.addAll(newSavedInternalActions);




            //sacuvaj sve players u bazi
            List<Player> playersFromDb = playerRepository.saveAll(tableGameToDb.getPlayers());


            //ako ima neki player i internal objekty  da nema id iz baze sad ga postavi
            List<PlayerData> allInternalPlayers = getAllPlayerData(tableGame);

            for (PlayerData playerData: allInternalPlayers){
                if (playerData.getId()==null || playerData.getId()==0){
                    for (Player playerFromDb: playersFromDb){
                        if (playerFromDb.getUuid().equals(playerData.getUuid())){
                            playerData.setId(playerFromDb.getId().intValue());
                            break;
                        }
                    }

                }
            }

            List<UserTableSession> userTableSessions = new ArrayList<>();
            for (PlayerData playerData: allInternalPlayers){
                if (playerData.getUser().getUserTableSession()!=null){
                    userTableSessions.add(playerData.getUser().getUserTableSession());
                }

            }
            userTableSessionService.saveAll(userTableSessions);

        }catch (Exception e){
          logger.error(e.getMessage(), e);
        }

    }

    private List<PlayerData> getAllPlayerData(TableGameInternalDTO tg){
        List<PlayerData> allPlayers = new ArrayList<>();
        if (tg.getPlayers()!=null) allPlayers.addAll(tg.getPlayers());
        if (tg.getPlayersToLeave()!=null) allPlayers.addAll(tg.getPlayersToLeave());
        if (tg.getNewPlayers()!=null) allPlayers.addAll(tg.getNewPlayers());
        return allPlayers;
    }

    //na pocetku igrice dodaje pare igracima
    private void addChipsToPlayers(){

        for( BuyChipsRequest chipsRequest: this.requestsToAddChips){
            for(PlayerData playerData: this.tableGame.getPlayers()){
                if(chipsRequest.getUserUuid().equals(playerData.getUser().getUuid())){
                    playerData.setHasSentAddChipsRequest(false);
                    logger.debug("dodajem cipove igracu " + playerData.getUser().getLogin() + " u iznosu: " +chipsRequest.getAmount());
                    try {
                        userTableSessionService.addChipsToTable(chipsRequest.getSession(), chipsRequest.getAmount());
                    }
                    catch (Exception ex){
                        System.out.println("nije uspeo da doda cipove");
                    }
                    break;
                }
            }

        }

        this.requestsToAddChips = new ArrayList<>();

    }

    protected void sendChatMessageForCommunityCards(){
        String message = "";
        switch (this.tableGame.getState()){
            case PREFLOP:
                message = "Preflop";
                break;
            case FLOP:
                message = "Flop";
                break;
            case TURN:
                message = "Turn";
                break;
            case RIVER:
                message = "River";
                break;
            case SHOWDOWN:
                message ="cards on table";
                break;
        }
        message = message + " " + tableGame.getCommunityCards().stream().map(Object::toString).collect(Collectors.joining(","));
        this.addMessage(new ActionInternalDTO(this.tableGame.getState(), message));
    }

    protected void sendChatMessageForDoubleCommunityCards(){
        String message = "second cards on table ";
        message = message + " " + tableGame.getSecondCommunityCards().stream().map(Object::toString).collect(Collectors.joining(","));
        this.addMessage(new ActionInternalDTO(this.tableGame.getState(), message));
    }

    protected void sendChatMessageForPlayerCards(){
        int delay = 100;
        for(PlayerData playerData: this.tableGame.getPlayers()){
            if (playerData.getAction()!=PlayerGameActionType.FOLD) {
                delay+=100;
                new Timer().schedule(
                        new TimerTask() {
                            @Override
                            public void run() {
                                String message = "<user>"+playerData.getUser().getNickname() + "</user>"+ "'s hand " + playerData.getHand().stream().map(Object::toString).collect(Collectors.joining(","));
                                addMessage(new ActionInternalDTO(playerData, tableGame.getState(), MessageType.SYSTEM_MESSAGE, message));
                            }
                        },
                        delay
                );

            }
        }
    }


}

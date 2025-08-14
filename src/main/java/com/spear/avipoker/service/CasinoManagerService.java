package com.spear.avipoker.service;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.Game;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.enumeration.*;
import com.spear.avipoker.repository.CasinoTableRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.dto.*;
import com.spear.avipoker.service.game.GameService;

import com.spear.avipoker.service.impl.game.holdem.HoldemGameServiceImpl;
import com.spear.avipoker.service.impl.game.omaha.OmahaGameServiceImpl;
import com.spear.avipoker.service.impl.game.pineapple.PineappleGameServiceImpl;

import com.spear.avipoker.web.rest.errors.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class CasinoManagerService {


    protected static final Logger log = LoggerFactory.getLogger(CasinoManagerService.class);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private CasinoTableRepository casinoTableRepository;

    @Autowired
    private SimpMessagingTemplate template; //this is template for sending Stomp messages manually


    @Autowired
    private UserRepository userRepository;

    private final String stompChannelName = "/topic/tables/";

    private HashMap<String, GameService> hmGameServices; //hash -mapa, key je table Uuid

    private HashMap<String, List<User>> hmTableSpectators;

    private HashMap<Long, ZonedDateTime> hmLoggedUsers; //key je id usera

    private List<CasinoTable> activeTables;

    @PostConstruct
    public void init() {

        //test
       // String enc = XORCrypt.encrypt("igor","key");
       // String dec = XORCrypt.decrypt(enc, "key");

        //AviPokerApplicationTestsTemp.testHandRanking();

        activeTables =  casinoTableRepository.findAllByStatusOrderByBigBlindAscGameAsc(CasinoTableStatus.ACTIVE);

        hmGameServices = new HashMap<>();
        hmTableSpectators = new HashMap<>();
        hmLoggedUsers = new HashMap<>();

        for (CasinoTable casinoTable : activeTables) {
            GameService instance = null;

            if (casinoTable.getStatus() == CasinoTableStatus.ACTIVE) {

                instance = createGameServiceInstance(casinoTable);
                instance.initGame(casinoTable.getGame());
                instance.setChannelName(this.stompChannelName + casinoTable.getUuid());
                instance.setNumOfSeats(casinoTable.getMaxPlayers());
                instance.setTableType(casinoTable.getType().toString());
                instance.setSmallAndBigBlind(casinoTable.getSmallBlind(), casinoTable.getBigBlind());
            }

            hmGameServices.put(casinoTable.getUuid(), instance);
            hmTableSpectators.put(casinoTable.getUuid(), new ArrayList<>());
        }

    }


    /*
        kreira instancu servisa. Drugi parameter - casinoTable - se injektuje u konstruktor instance
        svi service implementiraju GameService interfejs
     */

    private GameService createGameServiceInstance(CasinoTable casinoTable) {
        switch (casinoTable.getGame().getId().intValue()) {
            //https://www.netjstech.com/2018/11/passing-arguments-to-getbean-method-spring.html
            case Game.TEXAS_HOLDEM_ID:
                GameService instance = applicationContext.getBean(HoldemGameServiceImpl.class, casinoTable);
                return instance;
            case Game.OMAHA_ID:
                instance = applicationContext.getBean(OmahaGameServiceImpl.class, casinoTable);
                return instance;
            case Game.PINEAPPLE_ID:
                instance = applicationContext.getBean(PineappleGameServiceImpl.class, casinoTable);
                return instance;
            default:
                return null;
        }
    }

    public List<CasinoTableDTO> getActiveTables() {

        List<GameService> gameServices = new ArrayList<>(hmGameServices.values());
        User user =  userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);

        List<CasinoTable> result = new ArrayList<>();

        for(GameService gameService: gameServices){
            if(gameService!=null){
                if (user.getAppleUser()!=null && user.getAppleUser()==true){
                    //dodaj samo apple stolove
                    if (gameService.getCasinoTable().getAppleTable() == true){
                        result.add(gameService.getCasinoTable());
                    }
                }
                else {
                    //regularni useri
                    if (gameService.getCasinoTable().getAppleTable() == null || gameService.getCasinoTable().getAppleTable() == false ) {
                        result.add(gameService.getCasinoTable());
                    }
                }
            }
        }

        Collections.sort(result);

        return CasinoTableDTO.fromCasinoTables(result);


//        List<CasinoTable> activeTables = hmGameServices.values().stream()
//                .filter(x -> x.getCasinoTable().getStatus() == CasinoTableStatus.ACTIVE)
//                .map(x -> x.getCasinoTable()).collect(Collectors.toList());

        //return CasinoTableDTO.fromCasinoTables(activeTables);

    }


    private int totalUsersRegular = 0;
    private int totalUsersApple = 0;

    private int activeUsersCallCount = 0;

    public ActiveUsersDTO getActiveUsersCount()
    {
        ActiveUsersDTO result = new ActiveUsersDTO();

        User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);

        boolean appleUser = (user.getAppleUser()!=null && user.getAppleUser() == true);

        if (appleUser == false) {
            if (totalUsersRegular == 0 || activeUsersCallCount % 30 == 0) {
                totalUsersRegular = userRepository.getCountActivatedUsersRegular().intValue();
            }
        }
        else {
            if (totalUsersApple == 0 || activeUsersCallCount % 30 == 0) {
                totalUsersApple = userRepository.getCountActivatedUsersForApple().intValue();
            }
        }
        activeUsersCallCount++;


        int loggedInUsers = getLoggedUsers();
        if (loggedInUsers ==0) {
            loggedInUsers = 1; //mora barem jedan
        }

        int activeUsers = getAllActivePlayersUUID(appleUser).size();

        if (loggedInUsers < activeUsers)
        {
            loggedInUsers = activeUsers; //ne moze da ima manje ulogovanih od onih koji igraju
        }

        //privremeneo dak ne dodamo trecu labelu!!!!
        //result.setTotalUsers(loggedInUsers);
        if (appleUser==true){
            result.setTotalUsers(5 + totalUsersApple);
        }
        else {
            result.setTotalUsers(totalUsersRegular);
        }

        if (appleUser==true) {
            //quick and dirty za apple isti bro ulogovanih i playing now
            result.setLoggedInUsers(activeUsers);
        }
        else {
            result.setLoggedInUsers(loggedInUsers);
        }
        result.setActiveUsers(activeUsers);

        return  result;
    }


    protected ReentrantLock loggedUsersLock = new ReentrantLock();
    public void addLoggedUser(Long id)
    {
        loggedUsersLock.lock();
        try
        {
            hmLoggedUsers.put(id, ZonedDateTime.now());
            //getLoggedUsers();
        }
        finally {
            loggedUsersLock.unlock();
        }

    }

    public void addCurrentLoggedUser()
    {
        User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).orElse(null);
        if (user!=null)
        {
            addLoggedUser(user.getId());
        }
    }

    public int getLoggedUsers()
    {
        loggedUsersLock.lock();
        try
        {

            Iterator hmIterator = hmLoggedUsers.entrySet().iterator();
            ZonedDateTime now = ZonedDateTime.now();

            while (hmIterator.hasNext()) {
                Map.Entry mapElement = (Map.Entry)hmIterator.next();
                ZonedDateTime dateTime = (ZonedDateTime) mapElement.getValue();
                float durationSeconds = Math.abs(Duration.between(dateTime,now).getSeconds());

                if (durationSeconds > 60   )
                {
                    hmIterator.remove();
                }

            }
            return hmLoggedUsers.size();
        }
        finally {
            loggedUsersLock.unlock();
        }
    }

    public List<String> getAllActivePlayersUUID(boolean appleUser){

        List<GameService> gameServices = new ArrayList<>(hmGameServices.values());

        List<String> result = new ArrayList<>();

        for(GameService gameService: gameServices){
            if(gameService!=null){
                List<PlayerDTO> activePlayers = gameService.getActivePlayers();
                for(PlayerDTO player:activePlayers){
                    if (appleUser == player.isAppleUser()) {
                        result.add(player.getUuid());
                    }
                }
            }
        }

        Set<String> set = new HashSet<>(result);
        result.clear();
        result.addAll(set);
        return result;
    }

    public List<CasinoTableDTO> getMyActiveCasinoTables(){

        List<GameService> gameServices = new ArrayList<>(hmGameServices.values());

        List<CasinoTable> result = new ArrayList<>();

        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

        if (!oUser.isPresent()) {
            return null;
        }

        User user = oUser.get();

        for(GameService gameService: gameServices){
            if(gameService!=null){
                List<PlayerDTO> activePlayers = gameService.getActivePlayers();

                //int activeCountWithoutNewAndNoFunds = 0;
                for(PlayerDTO player:activePlayers){

                    if(player.getLogin().equals(user.getLogin())){
                        result.add(gameService.getCasinoTable());

                        try {
                            if (gameService.getTableGame().getState() == TableGameStatus.WAITING_FOR_PLAYERS) {
                                if (gameService.getTableGame().getPlayers().size() == 1) {
                                    gameService.playerPing();
                                }
                            }
                        }catch (Exception ex){}

                        break;
                    }
                }
            }
        }
        Collections.sort(result);

        return CasinoTableDTO.fromCasinoTables(result);
    }

    public String entryCodeCheck(JoinTableRequestDTO request) throws BadRequestException
    {

        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());
        if (!oUser.isPresent()) {
            throw new BadRequestException("Unknown user");
        }
        String nickname = oUser.get().getNickname();

        if (!hmGameServices.containsKey(request.getTableUuid())) {
            log.error("entry code check error, user: " + nickname + ", invalid table uuid: " + request.getTableUuid());
            throw new BadRequestException("Not allowed");
        }

        if (request.getEntryCode() == null || request.getEntryCode().isEmpty()){
            log.error("entry code check error, user: " + nickname + ", empty entry code ");
            throw new BadRequestException("Not allowed");
        }

       // GameService gameService = hmGameServices.get(request.getTableUuid());
        CasinoTable casinoTable = casinoTableRepository.findOneByUuid(request.getTableUuid()).get(); //gameService.getCasinoTable();

        if (request.getEntryCode().equals(casinoTable.getEntryCode()) == false){
            log.error("entry code check error, user: " + nickname + ", invalid entry code: " + request.getEntryCode() + ", for table uuid: " + request.getTableUuid());
            throw new BadRequestException("Not allowed");
        }


        //vrati locked uuid iz memorije, u bazi ne postoji to polje!!!!
        GameService gameService = hmGameServices.get(request.getTableUuid());

        //vracamo lcUuid, mozda se promenio od poslednjeg povlacenja podataka aplikacije
        return gameService.getCasinoTable().getLockedChangeUuid();

    }

    //na poziv join table proverava da li je sto lockovan
    //na poziv mtc kontrolera ne proverava
    public TableGameActionResultDTO joinTable(JoinTableRequestDTO data, boolean checkLockedTable) throws BadRequestException {
   // public TableGameActionResultDTO joinTable(DefaultUserRequestDTO data, boolean checkLockedTable) throws BadRequestException {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }

        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

        if (!oUser.isPresent()) {
            throw new BadRequestException("Unknown user");
        }

        User newUser = oUser.get();
        GameService gameService = hmGameServices.get(data.getTableUuid());

        //uzimamo iz baze casino table i lozinku svaki put
        Optional<CasinoTable> oCasinoTable = casinoTableRepository.findOneByUuid(data.getTableUuid());
        if (oCasinoTable.isPresent()==false){
            throw new BadRequestException("Not allowed");
        }
        CasinoTable casinoTable = oCasinoTable.get();
        gameService.getCasinoTable();

        if (checkLockedTable && casinoTable.getLocked()!=null && casinoTable.getLocked() == true){

            if (data.getEntryCode() ==null || data.getEntryCode().isEmpty()){
                throw new BadRequestException("Not allowed");
            }

            if (data.getEntryCode().toLowerCase().equals(casinoTable.getEntryCode().toLowerCase()) == false){
                throw new BadRequestException("Not allowed");
            }
        }

        List<User> spec = this.hmTableSpectators.get(data.getTableUuid());
        spec.add(newUser);
        this.hmTableSpectators.put(data.getTableUuid(), spec);

        //igor, fix da izbacimo zaostale igrace
        TableGameActionResultDTO tableGameActionResultDTO = gameService.onJoinTable();

//        TableGameActionResultDTO tableGameActionResultDTO = gameService.getCurrentTableGameState();

        List<GameResultDTO> results = tableGameActionResultDTO.getGameResults();
        results.add(new GameResultDTO(GameResultType.GAME_CHANNEL, this.stompChannelName + data.getTableUuid() + "/events"));
        results.add(new GameResultDTO(GameResultType.CHAT_CHANNEL, this.stompChannelName + data.getTableUuid() + "/chat"));
        tableGameActionResultDTO.setGameResults(results);

        return tableGameActionResultDTO;

    }

    public TableGameActionResultDTO leaveTable(DefaultUserRequestDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }

        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

        if (!oUser.isPresent()) {
            return null;
        }
        User userToLeave = oUser.get();
        GameService gameService = hmGameServices.get(data.getTableUuid());
        TableGameActionResultDTO tableGameActionResultDTO = gameService.leaveGame();
        List<User> spec = this.hmTableSpectators.get(data.getTableUuid());
        spec.remove(userToLeave);
        this.hmTableSpectators.put(data.getTableUuid(), spec);
        return tableGameActionResultDTO;
    }

    public String resetCasinoTable(DefaultUserRequestDTO data) {
        log.debug("request to reset table with uuid: " + data.getTableUuid());
        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

        if (!oUser.isPresent()) {
             throw new BadRequestException("Unknown user");
        }
        User currentUser = oUser.get();
        if (!currentUser.getLogin().startsWith("Yuda") &&   !currentUser.getLogin().startsWith("igor")){
            throw new BadRequestException("Not allowed");
        }


        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.resetCasinoTable();
    }

    public TableGameActionResultDTO joinGame(JoinGameRequestDTO data) throws Exception {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());
        if(this.getMyActiveCasinoTables().size()>=4){
            throw new BadRequestException("User is playing on maximum number of tables");
        }
        return gameService.joinGame(data);

    }

    public TableGameActionResultDTO payToPlayNext(DefaultUserRequestDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.payToPlayNext();
    }

    public TableGameActionResultDTO getPlayerCards(DefaultUserRequestDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.getPlayerCards();

    }

    public TableGameActionResultDTO discardCard(CardDiscardedDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.discardCard(data);

    }

    public TableGameActionResultDTO leaveGame(DefaultUserRequestDTO data) {
        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());
        return gameService.leaveGame();
    }

    public TableGameActionResultDTO playerAction(UserActionDTO userActionDTO) {

        if (!hmGameServices.containsKey(userActionDTO.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(userActionDTO.getTableUuid());
        return gameService.playerAction(userActionDTO);

    }

    public boolean doubleAllIn(DoubleAllInDTO doubleAllInDTO) {

        if (!hmGameServices.containsKey(doubleAllInDTO.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(doubleAllInDTO.getTableUuid());
        return gameService.doubleAllIn(doubleAllInDTO);

    }

    public void playerPing(DefaultUserRequestDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        Long userId = gameService.playerPing();

        addLoggedUser(userId);

        return;
    }

    public TableGameActionResultDTO reserveSeat(JoinGameRequestDTO data) {

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.reserveSeat(data);
    }

    public BigDecimal addChipsToTable(BuyInRequestDTO data){

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        return gameService.addChips(data);

    }


    public void sendMessage(MessageRequestDTO data){

        if (!hmGameServices.containsKey(data.getTableUuid())) {
            throw new BadRequestException("This table is not active");
        }
        GameService gameService = hmGameServices.get(data.getTableUuid());

        gameService.sendMessage(data);

    }

}

package com.spear.avipoker.service.impl;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserTableSession;
import com.spear.avipoker.repository.CasinoTableRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.repository.UserTableSessionRepository;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.UserBalanceService;
import com.spear.avipoker.service.UserTableSessionService;
import com.spear.avipoker.service.dto.BuyInValuesDTO;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Created by Igor on 28/11/2020.
 */
@Service
public class UserTableSessionServiceImpl implements UserTableSessionService {

    protected static final Logger log = LoggerFactory.getLogger(UserTableSessionService.class);

    @Autowired
    public UserTableSessionRepository userTableSessionRepository;

    @Autowired
    public UserRepository userRepository;

    @Autowired
    public CasinoTableRepository casinoTableRepository;

    @Autowired
    public UserBalanceService userBalanceService;


////    @PstCnstruct
//    public void init()
//    {
//
//        //NIKAKO OVO NE KORISTI
//        //zatvori sve sesije, posto je server restartovan ocigledno
//        closeAllActivePlayerTableSessions("Closing active user sessions on server start");
//
//    }
//    //zatvori sesije i vrati korisnicima pare
//    private void closAllActivePlayerTableSessions(String message)
//    {
//        //NIKAKO OVO NE KORISTI
//        List<UserTableSession> list = userTableSessionRepository.getAllActiveSessions();
//
//        for (UserTableSession userTableSession: list)
//        {
//            closeActieSession(userTableSession, message);   //NE NIKAKO!!!!!
//        }
//    }

    @Transactional
    @Override
    public UserTableSession startNewUserTableSession(User user, CasinoTable casinoTable, BigDecimal buyInAmount, String message)
    {

        BigDecimal userBalance = userBalanceService.getUserBalance(user, DateUtil.getCurrentIsraeliWeekNr());


        if (buyInAmount.compareTo(BigDecimal.ZERO) < 0)
        {
            throw new BadRequestException("Buy-in amount has to be greater than zero");
        }

        if ( userBalance.compareTo(buyInAmount) < 0)
        {
            throw new BadRequestException("Not enough funds");
        }

        List<UserTableSession> lLastSession = userTableSessionRepository.findLastForUserAndCasinoTable(user, casinoTable, PageRequest.of(0,1));
        if (lLastSession.size()>0 )
        {
            UserTableSession userTableSession = lLastSession.get(0);
            if (userTableSession.getEndTime()==null)
               closeActiveSession(userTableSession, "Closing active session in order to start new table session. Function startNewUserTableSession");
        }


        UserTableSession newSession = new UserTableSession();
        newSession.setUser(user);
        newSession.setCasinoTable(casinoTable);
        newSession.setStartTime(ZonedDateTime.now());
        newSession.setWeekNr(DateUtil.getCurrentIsraeliWeekNr());
        newSession.setUserStartBalance(userBalance);
        newSession.setStartBalance(buyInAmount);
        newSession.setCurrentBalance(buyInAmount);

        UserTableSession result = userTableSessionRepository.save(newSession);

        userBalanceService.subtractFromUserBalance(user,DateUtil.getCurrentIsraeliWeekNr(), buyInAmount, result.getId(), message);

        return result;

    }

    @Transactional
    @Override
    public void addChipsToTable(  UserTableSession session, BigDecimal amount){

        if (session.getWeekNr()!= DateUtil.getCurrentIsraeliWeekNr())
        {
            throw new BadRequestException("Cannot add chips at this moment");
        }

        if (session.getEndTime()!=null){
            throw new BadRequestException("Cannot add chips, session is closed");
        }

        //mozda mu se promenio balance u medjuvremenu
        BigDecimal balance = userBalanceService.getUserBalance(session.getUser(), session.getWeekNr());
        if (balance.compareTo(BigDecimal.ZERO) == 0){
            //nema para ignorisi
            return;
        }
        else if (balance.compareTo(amount) < 0) {
            //ako ima nesto para ali manje od onog sto zeli da doda, daj mu sve sto ima
            amount = balance;
        }

        //sad probaj da mu skines taj amount sa balansa
        try {
            userBalanceService.subtractFromUserBalance(session.getUser(), session.getWeekNr(), amount, session.getId(), "Add chips to the table");
        }
        catch (Exception ex){
            //ko zna sta se desilo, ignorisi zahtev
            log.error("Unexpected user balance during adding chips. Ignoring request");
            return;
        }

        //sad mozes u sesiji da promenis ove vrednosti!!!
        BigDecimal prevAddedBalance = BigDecimal.ZERO;

        if (session.getAddedBalance()!=null){
            prevAddedBalance = session.getAddedBalance();
        }

        session.setAddedBalance(prevAddedBalance.add(amount));
        session.setCurrentBalance(session.getCurrentBalance().add(amount));

        userTableSessionRepository.save(session);

    }

    @Override
    public BuyInValuesDTO getMinBuyInValueForReturningUser(String tableUuid) throws BadRequestException
    {
        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());

        if (!oUser.isPresent()){
            throw new BadRequestException("Unknown user");
        }

        User user = oUser.get();

        Optional<CasinoTable> oCasinoTable  = casinoTableRepository.findOneByUuid(tableUuid);

        if (!oCasinoTable.isPresent()){
            throw new BadRequestException("Unknown table");
        }
        CasinoTable casinoTable = oCasinoTable.get();
        BigDecimal amountForReturn =  getMinBuyInValueForReturningUser(user, casinoTable);

        BigDecimal userBalance = userBalanceService.getUserBalance(user, DateUtil.getCurrentIsraeliWeekNr());

        //vrati manju vrednost od ove dve
        BigDecimal maxValue = userBalance.min(BigDecimal.valueOf(casinoTable.getMaxBuyIn()));

        BuyInValuesDTO buyInValuesDTO = new BuyInValuesDTO();

        buyInValuesDTO.setUserBalance(userBalance);
        buyInValuesDTO.setAmountForReturn(amountForReturn);
        buyInValuesDTO.setTableMinBuyIn(BigDecimal.valueOf(casinoTable.getMinBuyIn()));
        buyInValuesDTO.setTableMaxBuyIn(BigDecimal.valueOf(casinoTable.getMaxBuyIn()));

        return buyInValuesDTO;

    }


    //koliko je ostavio na stolu u proteklih  6h  //24h
    //nova verzija 10 jan 2021, ne gleda se min max buy in table
    //vec samo da li je u proteklih 24h ostvatio profit sum(start-end)>0, ako jeste nastavlja sesiju

    @Override
    public BigDecimal getMinBuyInValueForReturningUser(User user, CasinoTable casinoTable)
    {
        //ako nema sesije vrati 0
        ZonedDateTime yesterday = ZonedDateTime.now().minusHours(6);//bilo je minusDays(1)
        BigDecimal profitLast24h = userTableSessionRepository.findProfitSinceDataTime(user, casinoTable, yesterday);
        if (profitLast24h == null)
            return BigDecimal.ZERO;

        if (profitLast24h.compareTo(BigDecimal.ZERO)>0) {
            List<UserTableSession> lLastSession = userTableSessionRepository.findLastForUserAndCasinoTable(user, casinoTable, PageRequest.of(0, 1));
            if (lLastSession.size() == 0)
                return  BigDecimal.ZERO;
            UserTableSession userTableSession = lLastSession.get(0);
            if (userTableSession.getEndBalance()==null ||   userTableSession.getEndBalance().compareTo(BigDecimal.valueOf(casinoTable.getMinBuyIn())) <0) {
                    return BigDecimal.ZERO; //ne moze manje od minBuyIna
            } else {

                return userTableSession.getEndBalance();
            }
        }
        else
            return BigDecimal.ZERO;

    }


//    //koliko je ostavio na stolu u proteklih 24h
//    // STARA VERZIJA
//    @Override
//    public BigDecimal getMinBuyInValueForReturningUser(User user, CasinoTable casinoTable)
//    {
//        //ako nema sesije vrati 0
//        List<UserTableSession> lLastSession = userTableSessionRepository.findLastForUserAndCasinoTable(user, casinoTable,PageRequest.of(0,1));
//        if (lLastSession.size() == 0)
//            return  BigDecimal.ZERO;
//        UserTableSession userTableSession = lLastSession.get(0);
//        if (userTableSession.getEndTime()==null)
//            return BigDecimal.ZERO; //ovde treba da baca gresku!!!!
//        else
//        {
//            long diffInHours = Math.abs(zonedDateTimeDifference(userTableSession.getEndTime(),ZonedDateTime.now(),  ChronoUnit.HOURS));
//            if (diffInHours<24) {
//                if (userTableSession.getEndBalance().compareTo (userTableSession.getStartBalance().add(userTableSession.getAddedBalance())) <= 0) {
//                    if(userTableSession.getEndBalance().compareTo (BigDecimal.valueOf(casinoTable.getMaxBuyIn())) >= 0){
//                        return userTableSession.getEndBalance();
//                    }
//                    return BigDecimal.ZERO;
//                }
//
//                if (userTableSession.getEndBalance().compareTo(BigDecimal.valueOf(casinoTable.getMinBuyIn())) <0) {
//                    return BigDecimal.ZERO; //ne moze manje od minBuyIna
//                } else {
//
//                    return userTableSession.getEndBalance();
//                }
//            }
//            else
//                return BigDecimal.ZERO;
//
//        }
//
//    }

    @Override
    public void saveAll(List<UserTableSession> sessionList) {
        userTableSessionRepository.saveAll(sessionList);
    }

    static long zonedDateTimeDifference(ZonedDateTime d1, ZonedDateTime d2, ChronoUnit unit){
        return unit.between(d1, d2);
    }


//vazno, nikako ne stavljaj transactional ovde
    @Override
    public UserTableSession closeActiveSession(UserTableSession userTableSession, String message) throws BadRequestException
    {
        if (userTableSession.getEndTime()!=null)
            throw  new BadRequestException("This user table session is already closed");

       User user = userTableSession.getUser();
       BigDecimal remainingMoney = userTableSession.getCurrentBalance();

       //vrati pare useru u balance kolonu
        userBalanceService.addToUserBalance(user, userTableSession.getWeekNr(), remainingMoney, userTableSession.getId(), message);

        userTableSession.setEndBalance(userTableSession.getCurrentBalance());
        userTableSession.setEndTime(ZonedDateTime.now());

        return userTableSessionRepository.save(userTableSession);

    }

    /**
     * Ako kojim slucajem jos uvek igra na kreju srede i pocetku cetvrtka, cim pocne prva igra u narednoj nedelji, zatvori mu sessiju, vrati pare u UserWeek kada je zapoceta nova sessija i zapocni novu
     * @param userTableSession
     * @return
     * @throws BadRequestException
     */
    @Override
    @Transactional
    public UserTableSession switchToNewWeekSession(UserTableSession userTableSession) throws BadRequestException
    {
        if (userTableSession.getEndTime()!=null)
            throw  new BadRequestException("This user table session is already closed");

        User user = userTableSession.getUser();
        long remainingMoney = userTableSession.getCurrentBalance().longValue();
        if (userTableSession.getWeekNr() == DateUtil.getCurrentIsraeliWeekNr())
        {
            //nema potrebe za promenom
            return  userTableSession;
        }

        closeActiveSession(userTableSession, "Closing active session from the last week on switch to the new week");

        //pocni novu sesiju sa istom sumom
        BigDecimal buyInAmount = userTableSession.getStartBalance();
        CasinoTable table = userTableSession.getCasinoTable();

       // closeActiveSession(userTableSession);
        return startNewUserTableSession(user, userTableSession.getCasinoTable(), buyInAmount, "Switch the the new week session");



    }


//    public Optional<UserTableSession> getLastUserTableSession(User user, CasinoTable casinoTable)
//    {
//        List<>
//        return userTableSessionRepository.findLastForUserAndCasinoTable(user, casinoTable, PageRequest.of(0,1));
//    }

//    public List<UserTableSession> getAllActiveUserTableSessions(User user)
//    {
//        return userTableSessionRepository.findAllActiveTableSessionsForUser(user);
//    }


}

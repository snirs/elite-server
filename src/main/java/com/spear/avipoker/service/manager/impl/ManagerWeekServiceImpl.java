package com.spear.avipoker.service.manager.impl;

import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserBalanceHistory;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.domain.manager.ManagerSettings;
import com.spear.avipoker.domain.manager.UserManager;
import com.spear.avipoker.repository.UserBalanceHistoryRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.repository.manager.ManagerWeekRepository;
import com.spear.avipoker.repository.manager.UserManagerRepository;
import com.spear.avipoker.service.UserWeekService;
import com.spear.avipoker.service.manager.ManagerSettingsService;
import com.spear.avipoker.service.manager.ManagerWeekService;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.errors.InternalServerErrorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Created by Igor on 16/12/2020.
 * Pogledaj dobro ovu klasu, sredom uvece se pokrece scheduled metoda da izgenerise Manager Week posdatke
 * ista metoda se ppokrece nakon startovanja serisa samo za tekucu nedelju!!!!!
 * VERZIJA U SUPER ADMINU SE RAZLIKUJE OD ORIGINALA JER NE SME DA IMA SCHEDULED ANOTACIJE, INACE CE DUPLO DA DODELI IGRACIMA
 */
@Service
public class ManagerWeekServiceImpl implements ManagerWeekService {

    protected static final Logger log = LoggerFactory.getLogger(ManagerWeekServiceImpl.class);

    Map<Integer, Object> locks = new HashMap<>();

    private final ManagerWeekRepository managerWeekRepository;

    private final ManagerSettingsService managerSettingsService;

    private final UserManagerRepository userManagerRepository;

    private final UserWeekService userWeekService;

    private final UserRepository userRepository;

    private final ApplicationProperties applicationProperties;

    private final UserBalanceHistoryRepository userBalanceHistoryRepository;

    public ManagerWeekServiceImpl(ManagerWeekRepository managerWeekRepository, ManagerSettingsService managerSettingsService, UserManagerRepository userManagerRepository, UserWeekService userWeekService, UserRepository userRepository, ApplicationProperties applicationProperties, UserBalanceHistoryRepository userBalanceHistoryRepository) {
        this.managerWeekRepository = managerWeekRepository;
        this.managerSettingsService = managerSettingsService;

        this.userManagerRepository = userManagerRepository;
        this.userWeekService = userWeekService;
        this.userRepository = userRepository;
        this.applicationProperties = applicationProperties;
        this.userBalanceHistoryRepository = userBalanceHistoryRepository;
    }


    //second, minute, hour, day of month, month, day(s) of week
    @Scheduled(cron = "0 45 8 * * TUE")
    private void generateManagerWeekDataForNextWeek()
    {
        //nemoj nikako da radis u super adminu ovo
        if (applicationProperties.getIsSuperAdmin() == false) {
            checkAndGenerateManagerDataForWeekNr(DateUtil.getCurrentIsraeliWeekNr() + 1);
        }
    }

    @PostConstruct
    private void generateManagerWeekDataForCurrentWeek() {
        //nemoj nikako da radis u super adminu ovo
        if (applicationProperties.getIsSuperAdmin() == false) {
            checkAndGenerateManagerDataForWeekNr(DateUtil.getCurrentIsraeliWeekNr());
        }
    }

    //trebalo bi samo za tekucu i sledecu nedelju da se ovo desava.
    //za tekucu prilikom paljenja programa
    //za sledecu pet minuta pre ponoci sredom!!!!
    private void checkAndGenerateManagerDataForWeekNr( int weekNr){

        List<User> managers = userRepository.findAllManagers();
        for (User manager: managers){
            Optional<ManagerWeek> managerWeek = getManagerWeek(manager, weekNr, true);
        }
    }

//
//    @Override
//    public Optional<ManagerWeek> getManagerWeek(User manager, int weekNr) {
//        return managerWeekRepository.findOneByManagerAndWeekNr(manager,weekNr);
//    }

    @Override
    public Optional<UserWeek> getUserWeek(User user, int weekNr) {
        Optional<UserWeek> oUserWeek = userWeekService.getUserWeek(user, weekNr);
        if (!oUserWeek.isPresent()){
            return  createUserWeekInTransaction(user, weekNr);
        }
        else
            return  oUserWeek;
    }


    //force create zovu scheduler sredom uvece ili postContruct
    // a pravi ga i admin prilikom kreiranja novog managera
    public Optional<ManagerWeek> getManagerWeek(User manager, int weekNr, boolean forceCreate) {

        if (!forceCreate && weekNr> DateUtil.getCurrentIsraeliWeekNr()){
            throw new BadRequestException("Cannot get manager data for time which is set in future");
        }
        Optional<ManagerWeek> oManagerWeek = managerWeekRepository.findOneByManagerAndWeekNr(manager, weekNr);
        if (oManagerWeek.isPresent())
            return oManagerWeek;
        else if (forceCreate || weekNr == DateUtil.getCurrentIsraeliWeekNr()){
            //ako je u pitanju nedelja pre nego sto je manager bio kreiran, nemoj da je kreiras
            int weekManagerCreated = DateUtil.getIsraeliWeekNrForDate(manager.getCreatedDate().atZone(ZoneOffset.UTC));
            if ( weekManagerCreated <= weekNr ) {

                return Optional.of(createManagerWeekForWeek(manager, weekNr));
            }
            else {

                //vrati prazno
                return oManagerWeek;
            }
            //  return Optional.of(createManagerWeekForWeek(manager, weekNr));
        }
        else {
            return  oManagerWeek;//prazan je
        }

    }

    //@Override
    public ManagerWeek save(ManagerWeek managerWeek) {
        return  managerWeekRepository.save(managerWeek);
    }


    private UserWeek saveUserWeek(UserWeek userWeek) {
        return userWeekService.save(userWeek);
    }

    private ManagerWeek createManagerWeekForWeek(User manager, int weekNr) {

        synchronized (this) {
            Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(manager);
            if (!oManagerSettings.isPresent()) {
                throw new InternalServerErrorException("Manager settings is not available");
            }
            ManagerSettings managerSettings = oManagerSettings.get();
            ManagerWeek managerWeek = new ManagerWeek();
            managerWeek.setManager(manager);
            managerWeek.setWeekNr(weekNr);
            managerWeek.setAssignedByAdmin(managerSettings.getWeeklyAssignedByAdmin());
            managerWeek.setAssignedToPlayers(0);
            managerWeek.setAddedByAdmin(0);
            managerWeek.setAddedToPlayers(0);


            managerWeek = save(managerWeek);

            //sad dodeli pare userima ovog managera

            List<UserManager> managerUsers = userManagerRepository.findAllByManager(manager);
            for (UserManager managerUser : managerUsers) {
                Optional<UserWeek> oUserWeek = userWeekService.getUserWeek(managerUser.getUser(), weekNr);

                if (!oUserWeek.isPresent())
                {
                    createUserWeekAndIncrementManagerPoints(managerUser.getUser(), manager, weekNr, managerWeek);
                }

            }

            return save(managerWeek);
        }

    }

    //ovo je kada se zove iz igre. a iz nekog razloga nije napravljen user week
    //getManagerWeek ce napraviti novu
    @Transactional
    private Optional<UserWeek> createUserWeekInTransaction(User user,  int weekNr){
        UserManager userManager = userManagerRepository.findOneByUser(user);
        if (userManager == null){
            throw new InternalServerErrorException("User doesn't have assigned manager");
        }
        //metoda getManagerWeek moze da napravi novu nedelju ako je weekNr jednaka tekucoj izraleskoj nedelji
        // to moze da se desi sredom uvece, i onda ce userWeek da bude kreirana
        //provei da li postoji userWeek opet
        Optional<ManagerWeek> oManagerWeek = getManagerWeek(userManager.getManager(), weekNr, false);
        if (!oManagerWeek.isPresent()){
            throw new InternalServerErrorException("Unknown manager week for user week!");
        }



        ManagerWeek managerWeek = oManagerWeek.get();
        UserWeek userWeek = createUserWeekAndIncrementManagerPoints(user, userManager.getManager(), weekNr, managerWeek);

        this.save(managerWeek);
        return Optional.of(userWeek);
    }

    public UserWeek createUserWeekAndIncrementManagerPoints(User user, User manager, int weekNr, ManagerWeek managerWeek){

        //proveri za svaki slucaj u bazi da li postoji, moze da se desi da ga je managerService kreirao
        Optional<UserWeek> oUserWeek = userWeekService.getUserWeek(user, weekNr);
        if (oUserWeek.isPresent()){
            return oUserWeek.get();
        }




        UserWeek userWeek = userWeekService.createUserWeek(user, weekNr, managerWeek.getRemainingAmount());
        managerWeek.setAssignedToPlayers( managerWeek.getAssignedToPlayers() + userWeek.getStartBalance() );
        return  userWeek;

    }


    @Override
    //@Transactional
    public BigDecimal updateUserWeekBalance(User user, Integer weekNr, BigDecimal changeAmount, boolean managerTransfer, Long userTableSessionId, String message) throws BadRequestException {


        synchronized(getLock(user)) {
            log.debug("updateUserWeekBalance for user: " + user.getNickname() + " inside lock, changeAmount: " + changeAmount + "");
            Optional<UserWeek> oUserWeek = getUserWeek(user, weekNr);
            if (!oUserWeek.isPresent()) {
                throw new BadRequestException("Could not fetch user week data");
            }
            UserWeek userWeek = oUserWeek.get();
            BigDecimal startAmount = userWeek.getBalance();
            log.debug("trenutni balans usera " + user.getNickname() +  " u bazi, pre promene je: " + startAmount);

            if (changeAmount.compareTo(BigDecimal.ZERO) != 0)
            {
                BigDecimal balance = userWeek.getBalance();

                BigDecimal newBalance = balance.add(changeAmount);
                if (newBalance.compareTo(BigDecimal.ZERO)  < 0)
                    throw new BadRequestException("User " + user.getNickname() + " balance cannot be less than zero");

                if (managerTransfer)
                {
                    UserManager userManager = userManagerRepository.findOneByUser(user);
                    Optional<ManagerWeek> oManagerWeek = getManagerWeek(userManager.getManager(), weekNr, false);
                    if (!oManagerWeek.isPresent()){
                        throw new InternalServerErrorException("Unknown manager week for user week!");
                    }
                    ManagerWeek managerWeek = oManagerWeek.get();

                    if (changeAmount.intValue() >0 && changeAmount.intValue() > managerWeek.getRemainingAmount()){
                        throw new BadRequestException("Not enough funds! Check total available amount for current week");
                    }


                    Integer addedBalance = userWeek.getAddedBalance() == null ? 0 : userWeek.getAddedBalance();
                    Integer newValue = addedBalance + changeAmount.intValue();
                    userWeek.setAddedBalance(newValue);

                    managerWeek.setAddedToPlayers(managerWeek.getAddedToPlayers() + changeAmount.intValue());
                    save(managerWeek);


                }

                userWeek.setBalance(newBalance);
                userWeek = saveUserWeek(userWeek);

                log.debug("updateUserWeekBalance for user: " +  user.getNickname()+ ", newBalance: " + newBalance + ", fromDb " + userWeek.getBalance());

                UserBalanceHistory userBalanceHistory = new UserBalanceHistory(user, weekNr, startAmount, changeAmount, newBalance, userTableSessionId, managerTransfer, message );
                userBalanceHistoryRepository.save(userBalanceHistory);

                return userWeek.getBalance();
            }
            else
            {
                return  userWeek.getBalance();
            }

        }
    }

    @Override
    public ManagerWeek adminAddToManagerWeek(User manager, Integer weekNr, Integer amount) throws BadRequestException {

        Optional<ManagerWeek> oManagerWeek = getManagerWeek(manager, weekNr, true);
        if (!oManagerWeek.isPresent()) {
            throw new BadRequestException("Could not fetch manager week data");
        }
        ManagerWeek managerWeek = oManagerWeek.get();

        if (amount <=0)
        {
            throw new BadRequestException("Amount has to be greater than zero");
        }

        managerWeek.setAddedByAdmin(managerWeek.getAddedByAdmin() + amount);


        ManagerWeek fromDb = save(managerWeek);
        return fromDb;

    }

    @Override
    public ManagerWeek adminSubtractFromManagerWeek(User manager, Integer weekNr, Integer amount) throws BadRequestException {

        Optional<ManagerWeek> oManagerWeek = getManagerWeek(manager, weekNr, true);
        if (!oManagerWeek.isPresent()) {
            throw new BadRequestException("Could not fetch manager week data");
        }
        ManagerWeek managerWeek = oManagerWeek.get();

        if (amount <=0)
        {
            throw new BadRequestException("Amount has to be greater than zero");
        }
        if (amount> managerWeek.getRemainingAmount())
        {
            throw new BadRequestException("Amount has to be lower than remaining manager week amount  ");
        }

        managerWeek.setAddedByAdmin(managerWeek.getAddedByAdmin() - amount);

        ManagerWeek fromDb = save(managerWeek);
        return fromDb;
    }

    private Object getLock(User user){
        int key = user.getId().intValue();
        if (!locks.containsKey(key))
            locks.put(key, new Object());

        return locks.get(key);

    }
}

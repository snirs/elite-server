package com.spear.avipoker.service.manager.impl;

import com.spear.avipoker.config.ApplicationProperties;
import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;
import com.spear.avipoker.domain.manager.ManagerSettings;
import com.spear.avipoker.domain.manager.UserManager;
import com.spear.avipoker.repository.PlayerRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.repository.UserWeekRepository;
import com.spear.avipoker.repository.manager.UserManagerRepository;
import com.spear.avipoker.security.SecurityUtils;
import com.spear.avipoker.service.UserBalanceService;
import com.spear.avipoker.service.UserService;
import com.spear.avipoker.service.dto.UserCreateRequestDTO;
import com.spear.avipoker.service.dto.UserStatusChangeRequestDTO;
import com.spear.avipoker.service.manager.ManagerSettingsService;
import com.spear.avipoker.service.manager.ManagerWeekService;
import com.spear.avipoker.service.manager.UserManagerService;
import com.spear.avipoker.service.manager.dto.*;
import com.spear.avipoker.service.manager.mapper.ManagedUserMapper;
import com.spear.avipoker.service.util.DateUtil;
import com.spear.avipoker.web.rest.errors.BadRequestException;
import com.spear.avipoker.web.rest.errors.InternalServerErrorException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import java.math.RoundingMode;
import java.time.ZonedDateTime;
import java.util.*;

/**
 * Created by Igor on 25/11/2020.
 */
@Service
public class UserManagerServiceImpl implements UserManagerService {

    private final AuthenticationManager authenticationManager;

    private final UserManagerRepository userManagerRepository;

    private final UserService userService;

    private final UserRepository userRepository;

    private final UserBalanceService userBalanceService;

    private final ManagedUserMapper managedUserMapper;

    private final UserWeekRepository userWeekRepository;

    private final ManagerSettingsService managerSettingsService;

    private final PlayerRepository playerRepository;

    private final ManagerWeekService managerWeekService;

    private final ApplicationProperties applicationProperties;

    public UserManagerServiceImpl(AuthenticationManager authenticationManager, UserManagerRepository userManagerRepository, UserService userService, UserRepository userRepository, UserBalanceService userBalanceService, ManagedUserMapper managedUserMapper, UserWeekRepository userWeekRepository, ManagerSettingsService managerSettingsService, PlayerRepository playerRepository, ManagerWeekService managerWeekService, ApplicationProperties applicationProperties) {
        this.authenticationManager = authenticationManager;
        this.userManagerRepository = userManagerRepository;
        this.userService = userService;
        this.userRepository = userRepository;
        this.userBalanceService = userBalanceService;
        this.managedUserMapper = managedUserMapper;
        this.userWeekRepository = userWeekRepository;
        this.managerSettingsService = managerSettingsService;
        this.playerRepository = playerRepository;
        this.managerWeekService = managerWeekService;
        this.applicationProperties = applicationProperties;
    }

    private User getCurrentUser() throws BadRequestException{
       // if (1==1) return userRepository.findById(482l).get();
        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());
        if (oUser.isPresent())
            return oUser.get();
        else
            throw new BadRequestException("Uknown user");
    }

    @Override
    public ManagerHomeDTO getHomeData() throws BadRequestException {
        return null;
    }

    @Override
    public ManagerSummaryWeekReportDTO getSummaryWeekReportForCurrentManager(int weekOffset) throws BadRequestException {
        User manager = getCurrentUser();
        return  getSummaryWeekReportForManager (manager, weekOffset);
    }

    @Override
    public ManagerSummaryWeekReportDTO getSummaryWeekReportForManager(User manager, int weekOffset) throws BadRequestException {


        Integer currentWeek = DateUtil.getCurrentIsraeliWeekNr();
        int weekNr = currentWeek + weekOffset;

        ManagerSummaryWeekReportDTO report = new ManagerSummaryWeekReportDTO();

        //set name
        report.setName(manager.getNickname());

        //set nr players
        //dole je uradjen ponove gleda se count u userWeek
        ZonedDateTime date = DateUtil.getEndDateTimeForIsraeliWeekNr(weekNr);

        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getManagerSettingsActiveOnDate(manager, date);
        if (!oManagerSettings.isPresent()) {
            throw new BadRequestException("Invalid manager configuration. Please contact administrator");
        }

        ManagerSettings managerSettings = oManagerSettings.get();

        Optional<ManagerWeek> oManagerWeek = managerWeekService.getManagerWeek(manager, weekNr, false);

        if (!oManagerWeek.isPresent()){

            if (weekOffset < 0) {

                //za nedelju unazad vrati sve nule
                report.setPointsAvailable(0);
                report.setPointsStart(0);
                report.setPointsAdded(0);
                report.setPointsSpent(0);
                report.setNrPlayers(0);
                report.setMyPlayersBalance(BigDecimal.ZERO);
                report.setPointsDone(BigDecimal.ZERO);
                return  report;
            }
            else {

                throw new BadRequestException("cannot fetch manager week for manager: " + manager.getLogin() + " and weekNr: " + weekNr);
            }
        }

        ManagerWeek managerWeek = oManagerWeek.get();
        report.setPointsStart(managerWeek.getAssignedByAdmin() + managerWeek.getAddedByAdmin());

        report.setPointsSpent(managerWeek.getAssignedToPlayers() + managerWeek.getAddedToPlayers());
        report.setPointsAvailable(report.getPointsStart() - report.getPointsSpent());

        int nrPlayers = userWeekRepository.countByManagerAndWeekNr(manager, weekNr);
        report.setNrPlayers(nrPlayers);

        //set points done
        BigDecimal totalHouseCommisionForMg = playerRepository.getSumHouseCommissionForManagerWeek(manager, weekNr);
        if (totalHouseCommisionForMg==null)
            totalHouseCommisionForMg = BigDecimal.ZERO;
        BigDecimal pointsDone = totalHouseCommisionForMg.multiply ( BigDecimal.valueOf(managerSettings.getPercentFromActions()).divide(BigDecimal.valueOf(100),2, RoundingMode.HALF_UP));

        //MathContext m2 = new MathContext(4);
        report.setPointsDone(pointsDone.setScale(2, BigDecimal.ROUND_HALF_EVEN));//.round(m2));

        BigDecimal playersBalance = userWeekRepository.getSumManagerPlayersBalanceForManagerWeek(manager, weekNr);

        report.setMyPlayersBalance(playersBalance);

        return report;

    }

    @Override
    public ManagerDetailedWeekReportDTO getDetailedWeekReportForCurrentManager(int weekOffset) throws BadRequestException {
        User manager = getCurrentUser();

        return getDetailedWeekReportForManager(manager, weekOffset);
    }
    //nova verzija
    @Override
    public ManagerDetailedWeekReportDTO getDetailedWeekReportForManager(User manager, int weekOffset) throws BadRequestException {

        Integer currentWeek = DateUtil.getCurrentIsraeliWeekNr();
        int weekNr = currentWeek + weekOffset;

        ZonedDateTime date = DateUtil.getEndDateTimeForIsraeliWeekNr(weekNr);
        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getManagerSettingsActiveOnDate(manager, date);
        if (!oManagerSettings.isPresent())
            throw new BadRequestException("Invalid manager configuration. Please contact administrator");

        ManagerSettings managerSettings = oManagerSettings.get();

        BigDecimal managerProvision = BigDecimal.valueOf(managerSettings.getPercentFromActions()).divide(new BigDecimal("100"),2, RoundingMode.HALF_UP);

        //nadji sve playere tog managera, njihovu tekucu nedelju
        List<UserWeek> allUsersWeek = userWeekRepository.findAllByManagerAndWeekNr(manager, weekNr);

        //ovo sluzi samo da proverimo da li mozda neki korisnik ima promenjen weekly start
        List<UserManager> allManagerUsers = userManagerRepository.findAllByManager(manager);

        //ovo su oni koji su odigrali bar jednu igru
        String[][] results = playerRepository.getManagerDetailedWeekReportItemsNative(manager.getId().intValue(), weekNr);
        List<ManagerDetailedWeekReportUserItemDTO> playersWithGames = new ArrayList<>();
        for (String[] row: results){
            ManagerDetailedWeekReportUserItemDTO item = getUserItemFromNativeQuery(row, managerProvision);
            playersWithGames.add(item);
        }

        //konacan spisak, oni koji su igrali igru i oni koji nisu
        List<ManagerDetailedWeekReportUserItemDTO> items = new ArrayList<>();

        ManagerDetailedWeekReportDTO report = new ManagerDetailedWeekReportDTO();


        for (UserWeek userWeek: allUsersWeek){
            boolean hasPlayerGame = false;

            for (ManagerDetailedWeekReportUserItemDTO player: playersWithGames){
                if (player.getNickname().equals(userWeek.getUser().getNickname())){
                    items.add(player);
                    hasPlayerGame = true;
                    break;
                }
            }

            if (hasPlayerGame == false){
                //dodaj default
                ManagerDetailedWeekReportUserItemDTO item = createForEmptyUserWeek(userWeek);
                items.add(item);
            }
        }

        //dodaj svima weekly start iz podesavanja
        for (ManagerDetailedWeekReportUserItemDTO item: items) {
            boolean found = false;
            for (UserManager userManager : allManagerUsers) {
                if (userManager.getUser().getId() == item.getUserId()){
                    found = true;
                    item.setWeeklyStart(userManager.getWeeklyStart());
                    break;
                }
            }
            if (!found) item.setWeeklyStart(0);
        }

        report.setWeekNr(weekNr);
        report.setUsers(items);

        //izracunaj sume
        BigDecimal sumBalance = BigDecimal.ZERO, sumStartBalance= BigDecimal.ZERO, sumProfit= BigDecimal.ZERO, sumAddedBalance= BigDecimal.ZERO;
        for (ManagerDetailedWeekReportUserItemDTO item: report.getUsers()){
            sumBalance = sumBalance.add(item.getBalance());
            sumStartBalance = sumStartBalance.add(item.getStartBalance());
            sumAddedBalance = sumAddedBalance.add(item.getAddedBalance());
            sumProfit = sumProfit.add(item.getProfit());
        }

        report.setSumBalance(sumBalance);
        report.setSumAddedBalance(sumAddedBalance);
        report.setSumStartBalance(sumStartBalance);
        report.setSumProfit(sumProfit);

        return report;
    }

    private ManagerDetailedWeekReportUserItemDTO getUserItemFromNativeQuery(String[] row,  BigDecimal managerProvision )
    {
        ManagerDetailedWeekReportUserItemDTO item = new ManagerDetailedWeekReportUserItemDTO();
        item.setUserId(Integer.parseInt(row[0]));
        item.setNickname(row[1]);
        item.setEnabled(Boolean.parseBoolean(row[2]));
        item.setStartBalance( new BigDecimal(row[3]).setScale(2, BigDecimal.ROUND_HALF_EVEN));
        item.setAddedBalance(new BigDecimal(row[4]).setScale(2, BigDecimal.ROUND_HALF_EVEN));
        item.setBalance(new BigDecimal(row[5]).setScale(2, BigDecimal.ROUND_HALF_EVEN));

        BigDecimal houseProfit = new BigDecimal(row[6]);
        BigDecimal managerProfit =  houseProfit.multiply(managerProvision).setScale(2, BigDecimal.ROUND_HALF_EVEN);
        item.setProfit(managerProfit);

        return  item;

    }

    private ManagerDetailedWeekReportUserItemDTO createForEmptyUserWeek(UserWeek userWeek)
    {
        ManagerDetailedWeekReportUserItemDTO item = new ManagerDetailedWeekReportUserItemDTO();
        item.setUserId(userWeek.getUser().getId().intValue());
        item.setNickname(userWeek.getUser().getNickname());
        item.setEnabled( userWeek.getUser().getActivated());
        item.setStartBalance(BigDecimal.valueOf(userWeek.getStartBalance()));
        item.setAddedBalance(BigDecimal.valueOf(userWeek.getAddedBalance()));
        item.setBalance(userWeek.getBalance());
        item.setProfit(BigDecimal.ZERO);

        return  item;

    }

    @Override
    public List<ManagedUserDTO> getManagerUsersForCurrentManager() {
        User manager = getCurrentUser();
        return getManagerUsersForManager(manager);
    }

    @Override
    public List<ManagedUserDTO> getManagerUsersForManager(User manager) {


        List<UserManager> list = userManagerRepository.findAllByManager(manager);
        List<ManagedUserDTO> result = managedUserMapper.fromUserManagerList(list);
        return result;

    }

    @Override
    public ManagedUserDTO setUserStatus(UserStatusChangeRequestDTO request) throws BadRequestException {

        User changedUser = userService.setUserStatus(request.getUserId(), request.isEnabled());

        UserManager userManager = changedUser.getUserManager();

        return managedUserMapper.fromUserManager(userManager);
    }

    //proverava da li postoji user i da li pripada tekucem manageru
    private User getAndVerifyUserForCurrentManager(Integer userId, User manager) throws BadRequestException {
        Optional<User> oUser = userRepository.findById(Long.valueOf(userId));
        if (!oUser.isPresent())
            throw new BadRequestException("Unknown user");
        User user = oUser.get();
        UserManager userManager = user.getUserManager();

        if (user.getUserManager().getManager()!= manager)
            throw new  BadRequestException("Unknown user");

        return user;
    }

    @Override
    public ManagedUserDTO transferToUser(Integer userId, Integer amount) throws BadRequestException {
        if (amount <=0)
            throw new BadRequestException("Amount has to be greater than zero");

        int weekNr = DateUtil.getCurrentIsraeliWeekNr();

        User manager = getCurrentUser();
        User user = getAndVerifyUserForCurrentManager(userId, manager);

        UserManager userManager = user.getUserManager();

        userBalanceService.managerTransfer(user, weekNr, BigDecimal.valueOf(amount ));

        return managedUserMapper.fromUserManager(userManager);
    }

    @Override
    public ManagedUserDTO transferFromUser(Integer userId, Integer amount) throws BadRequestException {

        if (amount <=0)
            throw new BadRequestException("Amount has to be greater than zero");

        int weekNr = DateUtil.getCurrentIsraeliWeekNr();

        User manager = getCurrentUser();
        User user = getAndVerifyUserForCurrentManager(userId, manager);

        UserManager userManager = user.getUserManager();

        BigDecimal currentBalance  = userBalanceService.getUserBalance(user, weekNr);

        if (currentBalance.compareTo(BigDecimal.valueOf( amount)) < 0)
            throw new BadRequestException("User does not have enough funds");

        userBalanceService.managerTransfer(user, weekNr,BigDecimal.valueOf( amount * -1) );

        return managedUserMapper.fromUserManager(userManager);
    }

    @Override
    public ManagedUserDTO createUserForCurrentManager(ManagedUserCreateRequestDTO newPlayer) throws BadRequestException {
        User manager = getCurrentUser();
        return createUserForManager(newPlayer, manager, false);
    }

    @Override
    public ManagedUserDTO createUserForApple(UserCreateRequestDTO newPlayer) throws BadRequestException {

        ManagedUserCreateRequestDTO fullRequestDTO = new ManagedUserCreateRequestDTO();
        fullRequestDTO.setNickname(newPlayer.getLogin());
        fullRequestDTO.setLogin(newPlayer.getLogin());
        fullRequestDTO.setWeeklyStart(0);

        int[] avatars = {77001,77004, 77005, 77009, 77011, 77013, 77014, 77015, 77020, 77028, 77033, 77036, 77044,77058, 77059, 77072, 78002, 78004, 78018, 78019, 78034, 78043, 78080 };
        int rnd = new Random().nextInt(avatars.length);
        fullRequestDTO.setAvatarId(avatars[rnd]);
        fullRequestDTO.setPassword(newPlayer.getPassword());

        User appleManager = userRepository.findOneByLogin(applicationProperties.getAppleManagerLogin()).get();
        return createUserForManager(fullRequestDTO, appleManager, true);
    }


    public ManagedUserDTO createUserForManager(ManagedUserCreateRequestDTO newPlayer, User manager, Boolean isAppleUser) throws BadRequestException {

        if (!isAppleUser && newPlayer.getWeeklyStart()<=0)
        {
            throw new BadRequestException("Weekly start has to be greater than zero");
        }

        ManagerWeek managerWeek = managerWeekService.getManagerWeek(manager, DateUtil.getCurrentIsraeliWeekNr(), true).get();

        //bez poena koje je dodao u toku nedelje
        int remainingManagerForStart = managerWeek.getAssignedByAdmin() - managerWeek.getAssignedToPlayers();
        if (newPlayer.getWeeklyStart()> remainingManagerForStart)
        {
            throw new BadRequestException("New user's weekly start amount exceeds your total weekly limit. Amount available: " + remainingManagerForStart);
        }

        if (newPlayer.getAvatarId()<=0)
        {
            throw new BadRequestException("Avatar Id has to be greater than zero");
        }

        try {
            User newUser = userService.createUser(newPlayer.getLogin(), newPlayer.getPassword(), newPlayer.getNickname(), manager.getLogin(), newPlayer.getAvatarId(), isAppleUser);

            UserManager newUserManager = new UserManager();

            newUserManager.setManager(manager);
            newUserManager.setUser(newUser);
            newUserManager.setWeeklyStart(newPlayer.getWeeklyStart());
            UserManager result = userManagerRepository.save(newUserManager);

            //pozovi week service da mu dodelimo pare i skinemo manageru
            managerWeekService.getUserWeek(newUser, DateUtil.getCurrentIsraeliWeekNr());

            return managedUserMapper.fromUserManager(result);
        }
        catch (BadRequestException bex){
            throw bex;
        }
        catch (Exception ex) {
            throw new InternalServerErrorException("Cannot create user");
        }
    }

    @Override
    public ManagedUserDTO editManagedUser(ManagedUserDTO managedUser) throws BadRequestException {
        return null;
    }

    @Override
    public ManagedUserDTO getManagedUser(Integer id) {
        return null;
    }

    @Override
    public ManagedUserDTO changeUserPassword(ChangePasswordRequestDTO requestDTO) {

        User manager = getCurrentUser();
        User user = getAndVerifyUserForCurrentManager(requestDTO.getUserId(), manager);

        UserManager userManager = user.getUserManager();

        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(manager.getLogin(), requestDTO.getManagerPassword());
            Authentication authentication = this.authenticationManager.authenticate(authenticationToken);
        }
        catch (Exception ex){
            throw new BadRequestException("Wrong manager password");
        }

        user = userService.changeUserPasswordUnconditional(requestDTO.getUserId(), requestDTO.getNewUserPassword());

        return  managedUserMapper.fromUserManager(user.getUserManager());
    }

    @Override
    public ManagedUserDTO updateUserWeekStart(ManagerUpdateUserWeekStartRequestDTO requestDTO) {

        User manager = getCurrentUser();
        User user = getAndVerifyUserForCurrentManager(requestDTO.getUserId(), manager);
        UserManager userManager = user.getUserManager();
        ManagerWeek managerWeek = managerWeekService.getManagerWeek(manager, DateUtil.getCurrentIsraeliWeekNr(), true).get();

        //prvo proveri iznos za tekucu nedelju
        boolean canUpdateWeeklyAmount = false;
        Integer amount = requestDTO.getNewWeekStart();
        Integer diff = amount - userManager.getWeeklyStart();

        if (amount < 0)
            throw new BadRequestException("Amount cannot be less than zero");
        if (amount == userManager.getWeeklyStart())
            throw new BadRequestException("New amount has to be different than current user week start ");
        if (amount < userManager.getWeeklyStart()){
            //novi nedeljni iznos je manji od tekuce verdnosti. to je ok
            canUpdateWeeklyAmount = true;
        }
        else {
            //ako je novi nedeljni iznos veci od tekuce vrednosti proveri da li manager ima dovoljno para na pocetku nedelje

            //tekuci iznos koliko mu treba nedeljno i koliko dobija od admina (ovde se nalazi i player kome hocemo da povecame, zato izracunaj razliku
            int remainingManagerForStart = managerWeek.getAssignedByAdmin() - managerWeek.getAssignedToPlayers();

            if (remainingManagerForStart < diff)
            {
                throw new BadRequestException("New user's weekly start amount exceeds your total weekly limit. Amount available: " + remainingManagerForStart);
            }
            else {
                canUpdateWeeklyAmount = true;
            }
        }

        if (canUpdateWeeklyAmount && requestDTO.getUpdateCurrentWeek() == true)
        {
            if (diff<0){
                //probaj da mu oduzmes pare, ako ne moze bacice metoda exception
                transferFromUser(user.getId().intValue(), diff * -1);
            }
            else
            {
                //probaj da mu dodas pare
                transferToUser(user.getId().intValue(), diff );
            }
        }

        if (canUpdateWeeklyAmount){
            userManager.setWeeklyStart(amount);
            UserManager result = userManagerRepository.save(userManager);
            return  managedUserMapper.fromUserManager(user.getUserManager());
        }
        else {
            //ovo ne treba da se desi
            return null;
        }

    }
}


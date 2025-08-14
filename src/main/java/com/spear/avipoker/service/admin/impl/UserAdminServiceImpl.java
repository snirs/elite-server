//package com.spear.avipoker.service.admin.impl;
//
//import com.spear.avipoker.domain.ManagerWeek;
//import com.spear.avipoker.domain.Player;
//import com.spear.avipoker.domain.User;
//import com.spear.avipoker.domain.manager.ManagerSettings;
//import com.spear.avipoker.repository.PlayerRepository;
//import com.spear.avipoker.repository.UserRepository;
//import com.spear.avipoker.repository.manager.ManagerSettingsRepository;
//import com.spear.avipoker.security.SecurityUtils;
//import com.spear.avipoker.service.UserService;
//import com.spear.avipoker.service.admin.UserAdminService;
//import com.spear.avipoker.service.admin.dto.*;
//import com.spear.avipoker.service.admin.mapper.ManagerMapper;
//import com.spear.avipoker.service.dto.UserStatusChangeRequestDTO;
//import com.spear.avipoker.service.manager.ManagerSettingsService;
//import com.spear.avipoker.service.manager.ManagerWeekService;
//import com.spear.avipoker.service.manager.dto.*;
//import com.spear.avipoker.service.util.DateUtil;
//import com.spear.avipoker.web.rest.errors.BadRequestException;
//import com.spear.avipoker.web.rest.errors.InternalServerErrorException;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//public class UserAdminServiceImpl implements UserAdminService {
//
//    private final AuthenticationManager authenticationManager;
//
//    private final ManagerSettingsRepository managerSettingsRepository;
//
//    private final UserService userService;
//
//    private final UserRepository userRepository;
//
//    private final ManagerMapper managerMapper;
//
//    private final ManagerSettingsService managerSettingsService;
//
//    private final ManagerWeekService managerWeekService;
//
//    private final PlayerRepository playerRepository;
//
//
//    public UserAdminServiceImpl(AuthenticationManager authenticationManager, ManagerSettingsRepository managerSettingsRepository, UserService userService, UserRepository userRepository, ManagerMapper managerMapper, ManagerSettingsService managerSettingsService, ManagerWeekService managerWeekService, PlayerRepository playerRepository) {
//        this.authenticationManager = authenticationManager;
//        this.managerSettingsRepository = managerSettingsRepository;
//        this.userService = userService;
//        this.userRepository = userRepository;
//        this.managerMapper = managerMapper;
//        this.managerSettingsService = managerSettingsService;
//        this.managerWeekService = managerWeekService;
//        this.playerRepository = playerRepository;
//    }
//
//    private User getCurrentAdmin() throws BadRequestException {
//        Optional<User> oUser = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin());
//        if (oUser.isPresent())
//            return oUser.get();
//        else
//            throw new BadRequestException("Uknown admin");
//    }
//
//    private User getManagerWithId(Integer userId) throws BadRequestException {
//        Optional<User> oUser = userRepository.findById(userId.longValue());
//        if (oUser.isPresent())
//            return oUser.get();
//        else
//            throw new BadRequestException("Uknown manager");
//    }
//
//
//    @Override
//    public AdminWeekReportDTO getWeekReport(int weekOffset) throws BadRequestException {
//
//        int currentWeek = DateUtil.getCurrentIsraeliWeekNr();
//        int weekNr = currentWeek + weekOffset;
//
//
//        List<AdminWeekReportManagerItemDTO> items = new ArrayList<>();
//        for( User manager :   userRepository.findAllManagers()){
//
//            Optional<ManagerWeek> oManagerWeek = managerWeekService.getManagerWeek(manager,weekNr);
//            if(!oManagerWeek.isPresent()){
//                continue;
//            }
//            ManagerWeek managerWeek = oManagerWeek.get();
//
//            Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(manager);
//            if(!oManagerSettings.isPresent()){
//                continue;
//            }
//            ManagerSettings managerSettings = oManagerSettings.get();
//
//            ManagerDTO managerDTO = managerMapper.fromManager(managerSettings);
//
//            AdminWeekReportManagerItemDTO managerItem = new AdminWeekReportManagerItemDTO();
//            managerItem.setNickname(managerDTO.getNickname());
//            managerItem.setLogin(managerDTO.getLogin());
//            managerItem.setUserId(managerDTO.getId().intValue());
//            BigDecimal totalAvailablePoints = BigDecimal.valueOf(managerWeek.getTotalAvailablePoints());
//            BigDecimal pointsStart = BigDecimal.valueOf(managerWeek.getPointsStart());
//            BigDecimal pointsAdded = BigDecimal.valueOf(managerWeek.getPointsAdded());
//            BigDecimal availablePoints = totalAvailablePoints.subtract(pointsStart).subtract(pointsAdded);
//            managerItem.setPointsAvaiable(availablePoints.setScale(2, BigDecimal.ROUND_HALF_EVEN));
//            managerItem.setWeeklyStart(BigDecimal.valueOf(managerSettings.getTotalAvailableWeekAmount()));
//            BigDecimal totalCommission = playerRepository.getTotalHouseCommissionForManagerWeek(manager, weekNr);
//            if (totalCommission==null)
//                totalCommission = BigDecimal.ZERO;
//            BigDecimal pointsDone = totalCommission.multiply ( BigDecimal.valueOf(managerSettings.getPercentFromActions()).divide(BigDecimal.valueOf(100)));
//            managerItem.setTotalCommission(totalCommission.setScale(2, BigDecimal.ROUND_HALF_EVEN));
//            managerItem.setManagerCommission(pointsDone.setScale(2, BigDecimal.ROUND_HALF_EVEN));
//
//            items.add(managerItem);
//
//        }
//
//        AdminWeekReportDTO report = new AdminWeekReportDTO();
//        report.setWeekNr(weekNr);
//        report.setManagers(items);
//
//        return report;
//    }
//
//    @Override
//    public List<ManagerDTO> getManagers() {
//
//        List<ManagerSettings> list = managerSettingsRepository.findAll();
//        List<ManagerDTO> result = managerMapper.fromManagerList(list);
//        return result;
//
//    }
//
//    @Override
//    public ManagerDTO setManagerStatus(UserStatusChangeRequestDTO request) throws BadRequestException {
//
//        User changedManager = userService.setUserStatus(request.getUserId(), request.isEnabled());
//
//        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(changedManager);
//
//        if (!oManagerSettings.isPresent()) {
//            throw new BadRequestException("Could not fetch manager settings data");
//        }
//
//        return managerMapper.fromManager(oManagerSettings.get());
//    }
//
//
//    @Override
//    public ManagerDTO transferToManager(Integer userId, BigDecimal amount) throws BadRequestException {
//        if (amount.compareTo(BigDecimal.ZERO) <=0)
//            throw new BadRequestException("Amount has to be greater than zero");
//
//        int weekNr = DateUtil.getCurrentIsraeliWeekNr();
//
//        User manager = getManagerWithId(userId);
//
//        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(manager);
//
//        if (!oManagerSettings.isPresent()) {
//            throw new BadRequestException("Could not fetch manager settings data");
//        }
//
//        managerWeekService.addAvailablePointsToManagerWeek(manager,weekNr, amount);
//
//        return managerMapper.fromManager(oManagerSettings.get());
//    }
//
//    @Override
//    public ManagerDTO transferFromManager(Integer userId, BigDecimal amount) throws BadRequestException {
//
//        if (amount.compareTo(BigDecimal.ZERO) <=0)
//            throw new BadRequestException("Amount has to be greater than zero");
//
//        int weekNr = DateUtil.getCurrentIsraeliWeekNr();
//
//        User manager = getManagerWithId(userId);
//
//        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(manager);
//
//        if (!oManagerSettings.isPresent()) {
//            throw new BadRequestException("Could not fetch manager settings data");
//        }
//
//        managerWeekService.subtractAvailablePointsToManagerWeek(manager,weekNr, amount);
//
//        return managerMapper.fromManager(oManagerSettings.get());
//    }
//
//
//    @Override
//    public ManagerDTO createManager(CreateNewManagerRequestDTO managerRequestDTO) throws BadRequestException {
//
//        User admin = getCurrentAdmin();
//
////        if (managerRequestDTO.getAvatarId()<=0)
////        {
////            throw new BadRequestException("Avatar Id has to be greater than zero");
////        }
//
//        try {
//            User newManager = userService.createUser(managerRequestDTO.getLogin(), managerRequestDTO.getPassword(), managerRequestDTO.getNickname(), admin.getLogin(), 77011);// za sada je zakucano isti avatar za sve managere
//
//            ManagerSettings managerSettings = new ManagerSettings();
//
//            managerSettings.setPercentFromActions(managerRequestDTO.getPercentFromCommission());
//            managerSettings.setManager(newManager);
//            managerSettings.setTotalAvailableWeekAmount(managerRequestDTO.getWeeklyStart());
//            ManagerSettings result = managerSettingsRepository.save(managerSettings);
//
//            managerWeekService.getManagerWeek(newManager, DateUtil.getCurrentIsraeliWeekNr());
//
//            return managerMapper.fromManager(result);
//        }
//        catch (BadRequestException bex){
//            throw bex;
//        }
//        catch (Exception ex) {
//            throw new InternalServerErrorException("Cannot create user");
//        }
//    }
//
//    @Override
//    public ManagerDTO editManager(ManagedUserDTO managedUser) throws BadRequestException {
//        return null;
//    }
//
//    @Override
//    public ManagerDTO getManager(Integer id) {
//        return null;
//    }
//
//    @Override
//    public ManagerDTO changeManagerPassword(ChangeManagerPasswordRequestDTO requestDTO) {
//
//        User manager = getManagerWithId(requestDTO.getManagerId());
//        User admin = getCurrentAdmin();
//
//
//
//        try {
//            UsernamePasswordAuthenticationToken authenticationToken =
//                    new UsernamePasswordAuthenticationToken(admin.getLogin(), requestDTO.getAdminPassword());
//            Authentication authentication = this.authenticationManager.authenticate(authenticationToken);
//        }
//        catch (Exception ex){
//            throw new BadRequestException("Wrong admin password");
//        }
//
//        manager = userService.changeUserPasswordUnconditional(requestDTO.getManagerId(), requestDTO.getNewManagerPassword());
//        Optional<ManagerSettings> oManagerSettings = managerSettingsService.getCurrentManagerSettings(manager);
//
//        if (!oManagerSettings.isPresent()) {
//            throw new BadRequestException("Could not fetch manager settings data");
//        }
//
//        return  managerMapper.fromManager(oManagerSettings.get());
//    }
//}

package com.spear.avipoker.web.rest.manager;

import com.spear.avipoker.service.AvatarService;
import com.spear.avipoker.service.dto.AvatarDTO;
import com.spear.avipoker.service.dto.UserCreateRequestDTO;
import com.spear.avipoker.service.dto.UserStatusChangeRequestDTO;
import com.spear.avipoker.service.manager.UserManagerService;
import com.spear.avipoker.service.manager.dto.*;
import com.spear.avipoker.web.rest.ResponseUtil;
import com.spear.avipoker.web.rest.TableGameController;
import com.spear.avipoker.web.rest.util.ErrorResponseUtility;
import com.spear.avipoker.web.rest.util.HeaderUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/manager")
@Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
public class UserManagerController {

    private final Logger log = LoggerFactory.getLogger(TableGameController.class);
    private static final String ENTITY_NAME = "UserManagerController";

    @Autowired
    private UserManagerService userManagerService;

    @Autowired
    private AvatarService avatarService;

    @GetMapping("/users")
    public ResponseEntity<List<ManagedUserDTO>> getManagedUsers() throws Exception  {

        try {
            List<ManagedUserDTO> result = userManagerService.getManagerUsersForCurrentManager();
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }

    }

    @PostMapping("/transfer-to-user")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> transferToUser(ManagerTransferRequestDTO transferRequest) throws Exception  {
        try {
            log.debug("manager request to transfer to user: " + transferRequest.getUserId() + " amount: " + transferRequest.getAmount());
            ManagedUserDTO result = userManagerService.transferToUser(transferRequest.getUserId(), transferRequest.getAmount().intValue());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @PostMapping("/update-user-weekly-start")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> updateUserWeeklyStart(ManagerUpdateUserWeekStartRequestDTO updateRequest) throws Exception  {
        try {
            log.debug("manager request to update user: " + updateRequest.getUserId() + ", weekly  start to: " + updateRequest.getNewWeekStart() + ", update current week: " + updateRequest.getUpdateCurrentWeek());
            ManagedUserDTO result = userManagerService.updateUserWeekStart(updateRequest);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }


    @PostMapping("/transfer-from-user")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> transferFromUser(ManagerTransferRequestDTO transferRequest) throws Exception  {
        try {
            log.debug("manager request to transfer from user: " + transferRequest.getUserId() + " amount: " + transferRequest.getAmount());
            ManagedUserDTO result = userManagerService.transferFromUser(transferRequest.getUserId(), transferRequest.getAmount().intValue());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }

    }

    @PostMapping("/week-report-summary")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagerSummaryWeekReportDTO> getWeekReportSummary(WeekReportRequestDTO requestDTO) throws Exception  {
        try {
            ManagerSummaryWeekReportDTO result = userManagerService.getSummaryWeekReportForCurrentManager(requestDTO.getWeekOffset());
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }

    }


    @PostMapping("/week-report-detailed")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagerDetailedWeekReportDTO> getWeekReportDetaled(WeekReportRequestDTO requestDTO) throws Exception  {
        try {
            ManagerDetailedWeekReportDTO result = userManagerService.getDetailedWeekReportForCurrentManager(requestDTO.getWeekOffset());
            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(result));

        }
        catch (Exception ex) {
            log.error("Cannot create week detailed report", ex);
            //throw ex;
            return ErrorResponseUtility.createBadRequest(ex);
        }

    }

    @PostMapping("/create-manager-user")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> createUser(ManagedUserCreateRequestDTO requestDTO) throws Exception  {
        try {
            log.debug("manager request to create user with nickname: " + requestDTO.getNickname() + ", with weekly start: " + requestDTO.getWeeklyStart());

//            ManagedUserDTO result = null;
//            for (int i =0; i < 150; i++) {
//                String name = "testuser" + i;
//                requestDTO.setLogin(name);
//                requestDTO.setNickname(name);
//                requestDTO.setPassword(name);
//
//                result = userManagerService.createUser(requestDTO);
//            }

            ManagedUserDTO result = userManagerService.createUserForCurrentManager(requestDTO);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }
//prebaceno u table controller
//    @PostMapping("/create-user")
//    public ResponseEntity<ManagedUserDTO> createAppleUser(UserCreateRequestDTO requestDTO) throws Exception  {
//        try {
//            log.debug("manager request to create Apple user with login: " + requestDTO.getLogin() + " and password: " + requestDTO.getPassword());
//
//            ManagedUserDTO result = userManagerService.createUserForApple(requestDTO);
//            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
//        }
//        catch (Exception ex) {
//            return ErrorResponseUtility.createBadRequest(ex);
//        }
//    }

    @PostMapping("/change-manager-user-password")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> changeManagerUserPassword(ChangePasswordRequestDTO requestDTO) throws Exception  {
        try {
            ManagedUserDTO result = userManagerService.changeUserPassword(requestDTO);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @GetMapping("/manager-all-avatars")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<List<AvatarDTO>> getAllAvatars() throws Exception  {
        try {
            List<AvatarDTO> avatars = avatarService.getAllAvatars();
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(avatars));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }
    }

    @PostMapping("/manager-set-user-status")
    @Secured({"ROLE_MANAGER", "ROLE_ADMIN"})
    public ResponseEntity<ManagedUserDTO> setUserStatus(UserStatusChangeRequestDTO requestDTO) throws Exception  {
        try {
            log.debug("manager request to change user: " + requestDTO.getUserId() + " enabled status to: " + requestDTO.isEnabled());
            ManagedUserDTO result = userManagerService.setUserStatus(requestDTO);
            return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
        }
        catch (Exception ex) {
            return ErrorResponseUtility.createBadRequest(ex);
        }

    }


}

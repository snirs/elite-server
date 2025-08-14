package com.spear.avipoker.service.manager;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.service.dto.UserCreateRequestDTO;
import com.spear.avipoker.service.dto.UserStatusChangeRequestDTO;
import com.spear.avipoker.service.manager.dto.*;
import com.spear.avipoker.web.rest.errors.BadRequestException;

import java.math.BigDecimal;
import java.util.List;


public interface UserManagerService {

    //sadrzaj prve strane - Dashboard
    ManagerHomeDTO getHomeData() throws BadRequestException;

    ManagerSummaryWeekReportDTO getSummaryWeekReportForCurrentManager(int weekOffset) throws BadRequestException;

    ManagerSummaryWeekReportDTO getSummaryWeekReportForManager(User manager, int weekOffset) throws BadRequestException;

    ManagerDetailedWeekReportDTO getDetailedWeekReportForCurrentManager(int weekOffset) throws BadRequestException;

    ManagerDetailedWeekReportDTO getDetailedWeekReportForManager(User manager, int weekOffset) throws BadRequestException;

    List<ManagedUserDTO> getManagerUsersForCurrentManager();

    List<ManagedUserDTO> getManagerUsersForManager(User manager);

    ManagedUserDTO setUserStatus(UserStatusChangeRequestDTO request) throws BadRequestException;

    ManagedUserDTO transferToUser(Integer userId, Integer amount) throws BadRequestException;

    ManagedUserDTO transferFromUser(Integer userId, Integer amount) throws BadRequestException;

    ManagedUserDTO createUserForCurrentManager(ManagedUserCreateRequestDTO newPlayer) throws BadRequestException;

    ManagedUserDTO createUserForApple(UserCreateRequestDTO newPlayer) throws BadRequestException;

    ManagedUserDTO editManagedUser(ManagedUserDTO managedUser) throws BadRequestException;

    ManagedUserDTO getManagedUser(Integer id) throws BadRequestException;

    ManagedUserDTO changeUserPassword(ChangePasswordRequestDTO requestDTO);

    ManagedUserDTO updateUserWeekStart(ManagerUpdateUserWeekStartRequestDTO requestDTO);
}

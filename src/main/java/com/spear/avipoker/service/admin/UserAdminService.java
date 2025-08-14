//package com.spear.avipoker.service.admin;
//
//import com.spear.avipoker.service.admin.dto.AdminWeekReportDTO;
//import com.spear.avipoker.service.admin.dto.ChangeManagerPasswordRequestDTO;
//import com.spear.avipoker.service.admin.dto.CreateNewManagerRequestDTO;
//import com.spear.avipoker.service.admin.dto.ManagerDTO;
//import com.spear.avipoker.service.dto.UserStatusChangeRequestDTO;
//import com.spear.avipoker.service.manager.dto.*;
//import com.spear.avipoker.web.rest.errors.BadRequestException;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//public interface UserAdminService {
//
//
//    //vrace status za izabranu nedelju: "-1" za proslu, "-2", za dve nedelje pre itd... do broja "-4"
//    AdminWeekReportDTO getWeekReport(int weekOffset) throws BadRequestException;
//
//    //vrace sve korisnike koji pripadaju trenutno ulogovanom manageru
//    //to su korisnici koji mu trenutno pripadaju
//    List<ManagerDTO> getManagers();
//
//    ManagerDTO setManagerStatus(UserStatusChangeRequestDTO request) throws BadRequestException;
//
//    ManagerDTO transferToManager(Integer userId, BigDecimal amount) throws BadRequestException;
//
//    ManagerDTO transferFromManager(Integer userId, BigDecimal amount) throws BadRequestException;
//
//    ManagerDTO createManager(CreateNewManagerRequestDTO newManager) throws BadRequestException;
//
//    ManagerDTO editManager(ManagedUserDTO managedUser) throws BadRequestException;
//
//    ManagerDTO getManager(Integer id) throws BadRequestException;
//
//    ManagerDTO changeManagerPassword(ChangeManagerPasswordRequestDTO requestDTO);
//}

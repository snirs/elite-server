package com.spear.avipoker.service.impl;

import com.spear.avipoker.domain.AppVersionMode;
import com.spear.avipoker.domain.enumeration.AppMode;
import com.spear.avipoker.repository.AppVersionModeRepository;
import com.spear.avipoker.service.dto.ServerStatusDTO;
import com.spear.avipoker.service.dto.ServerStatusRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AppModeServiceImpl {

    //kada vrati ovaj broj applikacija treba da se ponasa normalno
    private final Integer NORMAL_VERSION_CODE = 754129;
    @Autowired
    private AppVersionModeRepository appVersionModeRepository;

    public ServerStatusDTO getServerStatus(ServerStatusRequestDTO request){

        ServerStatusDTO serverStatusDTO = new ServerStatusDTO();
        serverStatusDTO.setStatus("OK");

        Optional<AppVersionMode> oAppVersionMode = appVersionModeRepository.findByIosBuildNumber(request.getBuildNumber());
        if (oAppVersionMode.isPresent()){
            AppVersionMode appVersionMode = oAppVersionMode.get();
            if (appVersionMode.appMode == AppMode.APPLE){
               serverStatusDTO.setVersion(1);
               return  serverStatusDTO;
            }
        }

       // u svim ostalim slucajevima vrati normal version code
        serverStatusDTO.setVersion(NORMAL_VERSION_CODE);
        return serverStatusDTO;
    }
}

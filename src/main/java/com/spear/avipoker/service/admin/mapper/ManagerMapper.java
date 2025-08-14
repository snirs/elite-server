package com.spear.avipoker.service.admin.mapper;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.ManagerSettings;
import com.spear.avipoker.domain.manager.UserManager;
import com.spear.avipoker.service.admin.dto.ManagerDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ManagerMapper {

    public ManagerDTO fromManager(ManagerSettings managerSettings){

        User user = managerSettings.getManager();

        ManagerDTO managerDTO = new ManagerDTO();

        managerDTO.setId(user.getId());
        managerDTO.setLogin(user.getLogin());
        managerDTO.setNickname(user.getNickname());
        managerDTO.setPercentFromCommission(managerSettings.getPercentFromActions());
        managerDTO.setWeeklyStart(managerSettings.getWeeklyAssignedByAdmin());
        managerDTO.setEnabled(user.getActivated());

        return managerDTO;

    }

    public List<ManagerDTO> fromManagerList(List<ManagerSettings> list){
        List<ManagerDTO> result = new ArrayList<>();
        for (ManagerSettings item: list)
        {
            result.add(this.fromManager(item));
        }
        return result;
    }
}

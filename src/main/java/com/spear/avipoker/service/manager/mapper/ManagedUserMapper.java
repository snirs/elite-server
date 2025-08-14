package com.spear.avipoker.service.manager.mapper;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.UserManager;
import com.spear.avipoker.service.manager.dto.ManagedUserDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Igor on 25/11/2020.
 */
@Service
public class ManagedUserMapper {

    public ManagedUserDTO fromUserManager(UserManager userManager){

        User user = userManager.getUser();

        ManagedUserDTO managedUserDTO = new ManagedUserDTO();

        managedUserDTO.setId(user.getId());
        managedUserDTO.setLogin(user.getLogin());
        managedUserDTO.setNickname(user.getNickname());
        managedUserDTO.setAvatarId(user.getAvatarId());
        managedUserDTO.setDeviceId(userManager.getDeviceId());
        managedUserDTO.setIp(userManager.getIp());
        managedUserDTO.setWeeklyStart(userManager.getWeeklyStart());
        managedUserDTO.setEnabled(user.getActivated());

        return managedUserDTO;

    }

    public List<ManagedUserDTO> fromUserManagerList(List<UserManager> list){
        List<ManagedUserDTO> result = new ArrayList<>();
        for (UserManager item: list)
        {
            result.add(this.fromUserManager(item));
        }
        return result;
    }
}

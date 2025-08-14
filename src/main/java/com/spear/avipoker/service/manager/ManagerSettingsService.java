package com.spear.avipoker.service.manager;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.ManagerSettings;

import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 */
public interface ManagerSettingsService {

    Optional<ManagerSettings> getCurrentManagerSettings(User manager);

    Optional<ManagerSettings> getManagerSettingsActiveOnDate(User manager, ZonedDateTime dateTime);

}

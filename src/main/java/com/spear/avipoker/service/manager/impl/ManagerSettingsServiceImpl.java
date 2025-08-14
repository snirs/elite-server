package com.spear.avipoker.service.manager.impl;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.ManagerSettings;
import com.spear.avipoker.repository.manager.ManagerSettingsRepository;
import com.spear.avipoker.service.manager.ManagerSettingsService;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 */
@Service
public class ManagerSettingsServiceImpl implements ManagerSettingsService {

    private final ManagerSettingsRepository managerSettingsRepository;

    public ManagerSettingsServiceImpl(ManagerSettingsRepository managerSettingsRepository) {
        this.managerSettingsRepository = managerSettingsRepository;
    }

    @Override
    public Optional<ManagerSettings> getCurrentManagerSettings(User manager) {
        return managerSettingsRepository.findCurrentForManager(manager);
    }

    @Override
    public Optional<ManagerSettings> getManagerSettingsActiveOnDate(User manager, ZonedDateTime dateTime) {
        return  managerSettingsRepository.findActiveOnDateForManager(manager, dateTime);
    }
}

package com.spear.avipoker.service;

import com.spear.avipoker.domain.AppVersionInfo;
import com.spear.avipoker.repository.AppVersionInfoRepository;
import org.springframework.stereotype.Service;

/**
 * Created by Igor on 07/01/2021.
 */
@Service
public class AppVersionInfoService {

    private static AppVersionInfo instance = null;

    private final AppVersionInfoRepository appVersionInfoRepository;

    public AppVersionInfoService(AppVersionInfoRepository appVersionInfoRepository) {
        this.appVersionInfoRepository = appVersionInfoRepository;
    }

    public AppVersionInfo getAppVersionInfo()
    {
        if (instance == null) {
             instance = appVersionInfoRepository.findById(1).get();
        }
        return instance;

    }

}

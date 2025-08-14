package com.spear.avipoker.repository;

import com.spear.avipoker.domain.AppVersionInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Created by Igor on 07/01/2021.
 */
@Repository
public interface AppVersionInfoRepository extends JpaRepository<AppVersionInfo, Integer> {
}

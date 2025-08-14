package com.spear.avipoker.repository.manager;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.ManagerSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 */
@Repository
public interface ManagerSettingsRepository extends JpaRepository<ManagerSettings, Long> {


   @Query("SELECT ms FROM ManagerSettings ms WHERE ms.manager=:manager AND ms.endTime is null")
   Optional<ManagerSettings>  findCurrentForManager (@Param("manager") User manager);

   @Query("SELECT ms FROM ManagerSettings ms WHERE ms.manager=:manager and ms.startTime< :date  and (ms.endTime is null or ms.endTime> :date )")
   Optional<ManagerSettings> findActiveOnDateForManager (@Param("manager") User manager, @Param("date")ZonedDateTime date);

}


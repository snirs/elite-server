package com.spear.avipoker.repository;

import com.spear.avipoker.domain.AppVersionMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppVersionModeRepository extends JpaRepository<AppVersionMode, Integer> {
    Optional<AppVersionMode> findByIosBuildNumber(Integer iosBuildNumber);

}

package com.spear.avipoker.repository.manager;

import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Created by Igor on 16/12/2020.
 */
@Repository
public interface ManagerWeekRepository extends JpaRepository<ManagerWeek, Long> {

    Optional<ManagerWeek> findOneByManagerAndWeekNr(User user, Integer weekNr);
}

package com.spear.avipoker.repository.manager;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.manager.UserManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserManagerRepository extends JpaRepository<UserManager, Long> {

    Optional<UserManager> findOneById(Long id);

    @Query(value = "SELECT um FROM UserManager um LEFT JOIN FETCH um.user WHERE um.manager = :manager")
    List<UserManager> findAllByManager(@Param("manager") User manager);

    @Query(value = "SELECT count(um) FROM UserManager um WHERE um.manager = :manager")
    Integer countAllByManager(@Param("manager") User manager);
//
//    @Query(value = "SELECT sum(um.weeklyStart) FROM UserManager um WHERE um.manager = :manager")
//    BigDecimal sumAllWeekStartByManager(@Param("manager") User manager);




    UserManager findOneByUser(User user);
}

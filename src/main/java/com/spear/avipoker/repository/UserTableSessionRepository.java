package com.spear.avipoker.repository;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserTableSession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Created by Igor on 28/11/2020.
 */

@Repository
public interface UserTableSessionRepository extends JpaRepository<UserTableSession, Long> {

//    @Modifying
//    @Query("UPDATE UserTableSession uts SET uts.endTime = :now WHERE uts.endTime is null")
//    int endAllSessions(@Param("now") ZonedDateTime now);


    @Query("SELECT uts FROM UserTableSession uts LEFT JOIN FETCH uts.user WHERE uts.endTime is null")
    List<UserTableSession> getAllActiveSessions();

    @Query("SELECT uts FROM UserTableSession uts WHERE uts.user=:user and uts.casinoTable= :casinoTable ORDER BY uts.startTime DESC ")
    List<UserTableSession> findLastForUserAndCasinoTable(@Param("user") User user, @Param("casinoTable") CasinoTable casinoTable, Pageable pageable );

    @Query("SELECT SUM(uts.endBalance - uts.startBalance) FROM UserTableSession uts WHERE uts.user=:user and uts.casinoTable= :casinoTable and uts.endTime> :dateTime")
    BigDecimal findProfitSinceDataTime(@Param("user") User user, @Param("casinoTable") CasinoTable casinoTable, @Param("dateTime") ZonedDateTime dateTime );



    @Query("SELECT uts FROM UserTableSession uts WHERE uts.user=:user and uts.endTime is null ")
    List<UserTableSession> findAllActiveTableSessionsForUser(@Param("user") User user);

//    @Query("SELECT uts FROM UserTableSession uts WHERE uts.user=:user and uts.endTime is null and uts.casino_table=:casino_table")
//    UserTableSession findTableSessionsForUserAndTable(@Param("user") User user, @Param("casino_table") CasinoTable casinoTable );
}

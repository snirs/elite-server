package com.spear.avipoker.repository;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 */
public interface UserWeekRepository   extends JpaRepository<UserWeek, Long> {

    Optional<UserWeek> findOneByUserAndWeekNr(User user, Integer weekNr);

    List<UserWeek> findAllByManagerAndWeekNr(User manager, Integer weekNr);

    //OVE VREDNOSTI SU U MANAGER WEEK OBJEKTU ALI OVO DOLE MOZE ZA PROVERU!!!
//    @Query(value = "SELECT sum(uw.startBalance) FROM UserWeek uw WHERE uw.manager = :manager and uw.weekNr = :weekNr" )
//    Integer sumWeekStartByManagerAndWeekNr(@Param("manager") User manager, @Param("weekNr") int weekNr);
//
//    @Query(value = "SELECT sum(uw.addedBalance) FROM UserWeek uw WHERE uw.manager = :manager and uw.weekNr = :weekNr" )
//    Integer sumWeekAddedByManagerAndWeekNr(@Param("manager") User manager, @Param("weekNr") int weekNr);

    @Query(value = "SELECT count(uw) FROM UserWeek uw WHERE uw.manager = :manager and uw.weekNr = :weekNr" )
    Integer countByManagerAndWeekNr(@Param("manager") User manager, @Param("weekNr") int weekNr);

    @Query(
            value = "SELECT SUM(balance) \n" +
                    "FROM UserWeek uw  \n" +
                    "WHERE uw.manager = :manager and uw.weekNr = :weekNr" )
    BigDecimal getSumManagerPlayersBalanceForManagerWeek(@Param("manager") User manager, @Param("weekNr") Integer weekNr );
}

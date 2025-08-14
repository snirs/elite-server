package com.spear.avipoker.repository;

import com.spear.avipoker.domain.Player;
import com.spear.avipoker.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;


/**
 * Created by Igor on 25/11/2020.
 */
@Repository
public interface PlayerRepository  extends JpaRepository<Player, Long> {

    /** Procitaj Commision rules.txt
     */

    @Query(
            //value = "SELECT SUM((p.amountForCommission/tg.amountForCommission) * tg.totalCommission) \n" +
            value = "SELECT SUM((p.amountForCommission/tg.amountForCommission) * tg.houseCommission) \n" +
                    "FROM Player p JOIN  p.tableGame tg \n" +
                    "WHERE p.manager = :manager and tg.weekNr = :weekNr" )
    BigDecimal getSumHouseCommissionForManagerWeek(@Param("manager") User manager, @Param("weekNr") Integer weekNr );

    //OVO JE METODA U SUPER ADMINU, OVDE JE ZAKOMENTARISANA!!!
    //    @Query(
    //            value = "SELECT " +
    //                    "SUM((p.amount_for_commission/tg.amount_for_commission) * tg.jackpot_commission) as jackpotCommission, \n" +
    //                    "SUM((p.amount_for_commission/tg.amount_for_commission) * tg.house_commission) as houseCommission, \n" +
    //                    "SUM((p.amount_for_commission/tg.amount_for_commission) * tg.total_commission) as totalCommission \n" +
    //                    "FROM player p JOIN  table_game tg on p.table_game_id = tg.id  WHERE p.manager_id = ?1 and week_nr = ?2\n", nativeQuery = true )
    //    List<ICommissionData> getSumCommissionsForManagerWeek(int managerId, int weekNr );


    @Query(

            value=
    "SELECT \n"+
           // promenjeno total u house commission mart 2021 "p.user_id as userId, u.nickname as nickname, u.activated as enabled, uw.start_balance as start, uw.added_balance as addedBalance, uw.balance as balance, Sum(((p.amount_for_commission/tg.amount_for_commission)*tg.total_commission)) as houseProfit\n"+

            "p.user_id as userId, u.nickname as nickname, u.activated as enabled, uw.start_balance as start, uw.added_balance as addedBalance, uw.balance as balance, " +
            "IFNULL( SUM(((p.amount_for_commission/tg.amount_for_commission)*tg.house_commission)),0) as houseProfit\n"+
            "FROM table_game tg \n"+
            "inner join player p on tg.id = p.table_game_id\n"+
            "inner join jhi_user u  on u.id = p.user_id\n"+
            "inner join user_manager um on um.user_id = p.user_id \n"+
            "inner join user_week uw on uw.user_id = p.user_id and uw.week_nr = tg.week_nr\n"+
            "where um.manager_id = ?1 and tg.week_nr = ?2 \n"+
            "group by p.user_id, uw.start_balance, uw.added_balance, uw.balance", nativeQuery = true)

    String[][] getManagerDetailedWeekReportItemsNative(int managerId, int weekNr);

}

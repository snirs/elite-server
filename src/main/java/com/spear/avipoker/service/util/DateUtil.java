package com.spear.avipoker.service.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

/**
 * Created by Ivan on 20/11/19.
 */

public class DateUtil {

    public static Date addSeconds(Date date, int seconds) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.SECOND, seconds);
        return calendar.getTime();
    }


    //sedmica u nasoj igrici pocinje utorkom u 9am po izraelskom vremenu

    public static int getCurrentIsraeliWeekNr()
    {
        //za test   ovo treba da bude 54 nedelja
//        ZonedDateTime jan_12_2021_7_am = ZonedDateTime.of ( LocalDate.of ( 2021 , 1 , 12 ) , LocalTime.of ( 7 , 0) , ZoneId.of ( "Asia/Jerusalem" ) );
//        int diff1 = getIsraeliWeekNrForDate(jan_12_2021_7_am);
//        System.out.println("nedelja za 11 jan 2021: " + diff1);
//
//        //ovo treba da bude 55
//        ZonedDateTime jan_12_2021_11_am = ZonedDateTime.of ( LocalDate.of ( 2021 , 1 , 12 ) , LocalTime.of ( 11 , 0) , ZoneId.of ( "Asia/Jerusalem" ) );
//        int diff2 = getIsraeliWeekNrForDate(jan_12_2021_11_am);
//        System.out.println("nedelja za 9 jan 2020: " + diff2);

        int diffNow = getIsraeliWeekNrForDate(ZonedDateTime.now());
        //System.out.println("nedelja za danas je: " + diffNow);

        return diffNow;

    }


    public static ZonedDateTime getStartDateTimeForIsraeliWeekNr(int weekNr) {
       ZonedDateTime result = ChronoUnit.WEEKS.addTo(dec_31_2019_12am_il, weekNr-1);
       return result;
    }

    public static ZonedDateTime getEndDateTimeForIsraeliWeekNr(int weekNr) {

        ZonedDateTime startOfNextWeek = getStartDateTimeForIsraeliWeekNr(weekNr+1);
        //oduzmi jednu sekundi
        return ChronoUnit.SECONDS.addTo(startOfNextWeek, -1);
    }

    //broj nedelje se racuna od 31. dec 2019. u podne, to je bio utorak
    private static ZonedDateTime dec_31_2019_12am_il = ZonedDateTime.of ( LocalDate.of ( 2019 , 12 , 31 ) , LocalTime.of ( 12 , 0) , ZoneId.of ( "Asia/Jerusalem" ) );


    public static int getIsraeliWeekNrForDate(ZonedDateTime dateTime)
    {

        Long diffDays = ChronoUnit.DAYS.between(dec_31_2019_12am_il, dateTime);

        //uzmi razliku dana u odnosu na 31.dec.2019 9AM, i podeli celobrojno sa sedam, i dodaj jedan
        //npr. 3.jan.2020 u 7am je prva nedelja   (razlika je  2/7 =>0, 0+1 = 1)
        //npr. 3.jan.2020 u 10am je prva nedelja  (razlika je  3/7 =>0, 0+1 = 1)
        //     7.jan 2020 u 7am je i dalje prva   (razlika je  6/7 =>0, 0+1 = 2)
        //     7.jan 2020 u 10am je druga         (razlika je  7/7 =>1, 1+1 = 2)

        int result = (int) (diffDays/7 + 1);

        return result;
    }

    public static long timeDiff(ZonedDateTime d1, ZonedDateTime d2, ChronoUnit unit){
        return Math.abs(unit.between(d1, d2));
    }


}

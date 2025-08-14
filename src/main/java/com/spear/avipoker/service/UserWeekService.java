package com.spear.avipoker.service;

import com.spear.avipoker.domain.ManagerWeek;
import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserWeek;

import java.util.Optional;

/**
 * Created by Igor on 04/12/2020.
 * manager week service je zaduzen za user week service!!!! niko drugi ne bi trebalo da poziva user week service
 */
public interface UserWeekService {

    Optional<UserWeek> getUserWeek(User user, int weekNr);

    UserWeek save(UserWeek userWeek);

    UserWeek createUserWeek(User user, Integer weekNr, Integer availableManagerSum);

}

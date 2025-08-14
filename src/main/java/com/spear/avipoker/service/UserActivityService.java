package com.spear.avipoker.service;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserActivity;
import com.spear.avipoker.repository.UserActivityRepository;
import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
public class UserActivityService {

    private final UserActivityRepository userActivityRepository;

    private final UserRepository userRepository;

    public UserActivityService(UserActivityRepository userActivityRepository, UserRepository userRepository) {
        this.userActivityRepository = userActivityRepository;
        this.userRepository = userRepository;
    }

    public UserActivity getForCurrentUser(){

        User user = userRepository.findOneByLogin(SecurityUtils.getCurrentUserLogin()).get();
        Optional<UserActivity> oUserActivity =  userActivityRepository.findOneByUser(user);
        if (oUserActivity.isPresent() ){
            return oUserActivity.get();
        }
        else {
            UserActivity userActivity = new UserActivity();
            userActivity.setUser(user);
            userActivity.setXorDecryptErrorCount(0);
            return userActivityRepository.save(userActivity);
        }
    }

    public void reportActivityForCurrentUser()
    {
        UserActivity userActivity = getForCurrentUser();
        userActivity.setLastActivityServerDateTime(ZonedDateTime.now());
        userActivityRepository.save(userActivity);
    }

    public void incrementXorErrorCountForCurrentUser()
    {
        UserActivity userActivity = getForCurrentUser();
        if (userActivity.getXorDecryptErrorCount() == 0){
            userActivity.setXorDecryptErrorCount(1);
        }
        else {
            userActivity.setXorDecryptErrorCount(userActivity.getXorDecryptErrorCount() +1);
        }
        userActivityRepository.save(userActivity);
    }

    public UserActivity save (UserActivity userActivity){
        return  userActivityRepository.save(userActivity);
    }
}

package com.spear.avipoker.web.rest;

import com.spear.avipoker.service.UserActivityService;
import com.spear.avipoker.service.UserService;

import com.spear.avipoker.service.dto.UserSelfDTO;
import com.spear.avipoker.web.rest.util.ErrorResponseUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Created by Igor on 04/10/2020.
 */
@RestController
@RequestMapping("/api")
public class UserController {

    private static final String ENTITY_NAME = "userManagement";
    private final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    private final UserActivityService userActivityService;


    public UserController(UserService userService, UserActivityService userActivityService) {
        this.userService = userService;

        this.userActivityService = userActivityService;
    }

    @GetMapping("/user/self")
    //@Timed
    ResponseEntity<UserSelfDTO> getUserSelf() {
        try {
            UserSelfDTO user = userService.getUserSelfData();

            //ovo sluzi da se ne bi logovao sa dva uredjaja
            userActivityService.reportActivityForCurrentUser();

            return ResponseUtil.wrapOrNotFound(Optional.ofNullable(user));
        }

        catch (Exception ex) {
            log.error("cannot fetch user data: " ,ex);
            return ErrorResponseUtility.createBadRequest(ex);
            //return ResponseEntity.badRequest().headers(HeaderUtil.createFailureAlert(ENTITY_NAME, "forbiden", ex.getMessage())).body(null);
        }
    }

}

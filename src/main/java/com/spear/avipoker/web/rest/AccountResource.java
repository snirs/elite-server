package com.spear.avipoker.web.rest;



import com.spear.avipoker.repository.UserRepository;
import com.spear.avipoker.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * REST controller for managing the current user's account.
 */
@RestController
@RequestMapping("/api")
public class AccountResource {

    private final Logger log = LoggerFactory.getLogger(AccountResource.class);

    private final UserRepository userRepository;

    private final UserService userService;

    public AccountResource(UserRepository userRepository, UserService userService) {

        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping(path = "/get_password_hash/{password}",
        produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> createPasswordHash(@PathVariable String password) {

        String result = userService.getHash(password);
        return ResponseUtil.wrapOrNotFound (Optional.ofNullable(result));
    }
}

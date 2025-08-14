package com.spear.avipoker.repository;

import com.spear.avipoker.domain.LoginAttempt;
import com.spear.avipoker.domain.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    //List<LoginAttempt> findByIpAndDateTimeGreaterThanOrderByDateTimeDesc(String ip, ZonedDateTime dateTime, Pageable page);

    Optional<LoginAttempt> findFirstByUserAndSuccessOrderByDateTimeDesc(User user, Boolean success);

    List<LoginAttempt> findByUsernameAndTimeoutValidAndPasswordValidAndDateTimeGreaterThanOrderByDateTimeDesc(String username, Boolean timeoutValid, Boolean passwordValid, ZonedDateTime dateTime, Pageable page);

    //proverava da li sa istog ip-a stigao login zahtev za nekog drugog usera
    Optional<LoginAttempt> findFirstByUsernameNotAndIpAndDateTimeGreaterThanOrderByDateTimeDesc(String username, String ip, ZonedDateTime dateTime);


}
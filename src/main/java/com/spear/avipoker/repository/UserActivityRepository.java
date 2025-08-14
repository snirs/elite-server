package com.spear.avipoker.repository;

import com.spear.avipoker.domain.User;
import com.spear.avipoker.domain.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    public Optional<UserActivity> findOneByUser(User user);
}

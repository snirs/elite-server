package com.spear.avipoker.repository;

import com.spear.avipoker.domain.PlayerAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlayerActionRepository extends JpaRepository<PlayerAction, Long> {
}

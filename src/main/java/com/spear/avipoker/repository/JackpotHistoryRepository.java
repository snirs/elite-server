package com.spear.avipoker.repository;

import com.spear.avipoker.domain.Game;
import com.spear.avipoker.domain.JackpotHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JackpotHistoryRepository extends JpaRepository<JackpotHistory, Long> {
    public Optional<Game> findOneById(Long id);
}

package com.spear.avipoker.repository;


import com.spear.avipoker.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    public Optional<Game> findOneById(Long id);
}

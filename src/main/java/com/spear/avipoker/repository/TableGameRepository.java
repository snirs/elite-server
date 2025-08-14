package com.spear.avipoker.repository;

import com.spear.avipoker.domain.TableGame;
import com.spear.avipoker.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TableGameRepository extends JpaRepository<TableGame, Long> {

    public Optional<TableGame> findOneById(Long id);

    List<TableGame> findByWeekNr(Integer weekNr);


}

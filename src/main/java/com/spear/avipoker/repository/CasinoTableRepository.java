package com.spear.avipoker.repository;

import com.spear.avipoker.domain.CasinoTable;
import com.spear.avipoker.domain.enumeration.CasinoTableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CasinoTableRepository extends JpaRepository<CasinoTable, Long> {
    List<CasinoTable> findAllByStatusOrderByBigBlindAscGameAsc(CasinoTableStatus status);

    Optional<CasinoTable> findOneByUuid(String uuid);
}

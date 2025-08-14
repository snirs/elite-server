package com.spear.avipoker.repository;

import com.spear.avipoker.domain.ErrorReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Created by Igor on 15/01/2021.
 */
@Repository
public interface ErrorReportRepository  extends JpaRepository<ErrorReport, Long> {
}

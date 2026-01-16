package com.psi.Bijuli_Workspace.accounting.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;

@Repository
public interface FinancialYearRepository
        extends JpaRepository<FinancialYear, Long> {

    // ===========================
    // FIND FINANCIAL YEAR BY DATE
    // ===========================
    Optional<FinancialYear>
        findByStartDateAdLessThanEqualAndEndDateAdGreaterThanEqual(
            LocalDate date1, LocalDate date2
        );

    // ===========================
    // FIND OPEN FINANCIAL YEAR
    // ===========================
    @Query("""
        SELECT fy
        FROM FinancialYear fy
        WHERE fy.status = com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus.OPEN
    """)
    Optional<FinancialYear> findCurrentFinancialYear();

    // ===========================
    // GENERIC HELPERS
    // ===========================
    Optional<FinancialYear> findByStatus(FinancialYearStatus status);

    boolean existsByStatus(FinancialYearStatus status);

    boolean existsByBsYear(Integer bsYear);
}

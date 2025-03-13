package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.BSADMapping;

public interface BSADMappingRepository extends JpaRepository<BSADMapping, Long> {
    Optional<BSADMapping> findByBsMonthAndBsYear(int bsMonth, int bsYear);
    Optional<BSADMapping> findFirstByAdMonthStartLessThanEqualOrderByAdMonthStartDesc(LocalDate adDate);
}
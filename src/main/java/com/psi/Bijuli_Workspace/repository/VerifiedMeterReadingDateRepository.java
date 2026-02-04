package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;

@Repository
public interface VerifiedMeterReadingDateRepository
        extends JpaRepository<VerifiedMeterReadingDate, Long> {

    VerifiedMeterReadingDate findFirstByOrderByIdAsc();

    boolean existsBy();
}

package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.RecurringRates;

@Repository
public interface RecurringRatesRepository extends JpaRepository<RecurringRates, Long> {
    
    List<RecurringRates> findByActiveTrue();
}
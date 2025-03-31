package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.SetupCharge;

@Repository
public interface SetupChargeRepository extends JpaRepository<SetupCharge, Long> {
    Optional<SetupCharge> findByName(String name);
}
package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.PrinterSettings;

@Repository
public interface PrinterSettingsRepository extends JpaRepository<PrinterSettings, Long> {
}

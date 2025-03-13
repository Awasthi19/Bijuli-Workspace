package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.LedgerEntry;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByCustomerIdOrderByDateDesc(Long customerId);
    Optional<LedgerEntry> findByReceiptNumber(String receiptNumber);
}
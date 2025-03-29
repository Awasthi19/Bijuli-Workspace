package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.psi.Bijuli_Workspace.model.LedgerEntry;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByCustomerIdOrderByDateDesc(Long customerId);
    Optional<LedgerEntry> findByReceiptNumber(String receiptNumber);

    @Query("SELECT l.receiptNumber FROM LedgerEntry l WHERE l.receiptNumber LIKE :prefix% ORDER BY l.receiptNumber DESC")
    String findLatestReceiptNumberByPrefix(@Param("prefix") String prefix);

}
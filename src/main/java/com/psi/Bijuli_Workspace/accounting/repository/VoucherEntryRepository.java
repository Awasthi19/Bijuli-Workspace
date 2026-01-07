package com.psi.Bijuli_Workspace.accounting.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;

@Repository
public interface VoucherEntryRepository extends JpaRepository<VoucherEntry, Long> {
    
    List<VoucherEntry> findByAccountId(Long accountId);
    
    @Query("SELECT ve FROM VoucherEntry ve " +
           "WHERE ve.account.id = :accountId " +
           "AND ve.voucher.voucherDate BETWEEN :startDate AND :endDate " +
           "ORDER BY ve.voucher.voucherDate, ve.voucher.id")
    List<VoucherEntry> findByAccountIdAndDateRange(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT ve FROM VoucherEntry ve " +
           "WHERE ve.account.id = :accountId " +
           "ORDER BY ve.voucher.voucherDate, ve.voucher.id")
    List<VoucherEntry> findByAccountIdOrderByDate(@Param("accountId") Long accountId);
}
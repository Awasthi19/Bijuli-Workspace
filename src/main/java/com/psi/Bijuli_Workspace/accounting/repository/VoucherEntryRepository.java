package com.psi.Bijuli_Workspace.accounting.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;

@Repository
public interface VoucherEntryRepository extends JpaRepository<VoucherEntry, Long> {

    // =========================
    // POSTED ENTRIES ONLY
    // =========================

    @Query("""
                SELECT ve
                FROM VoucherEntry ve
                WHERE ve.account.id = :accountId
                  AND ve.voucher.status = :status
                ORDER BY ve.voucher.voucherDate, ve.voucher.id
            """)
    List<VoucherEntry> findPostedByAccount(
            @Param("accountId") Long accountId,
            @Param("status") VoucherStatus status);

    @Query("""
                SELECT ve
                FROM VoucherEntry ve
                WHERE ve.account.id = :accountId
                  AND ve.voucher.status = :status
                  AND ve.voucher.voucherDate BETWEEN :startDate AND :endDate
                ORDER BY ve.voucher.voucherDate, ve.voucher.id
            """)
    List<VoucherEntry> findPostedByAccountAndDateRange(
            @Param("accountId") Long accountId,
            @Param("status") VoucherStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT ve FROM VoucherEntry ve " +
            "JOIN ve.voucher v " +
            "WHERE ve.account.id = :accountId " +
            "AND v.voucherDate BETWEEN :startDate AND :endDate " +
            "AND v.status = 'POSTED' " +
            "ORDER BY v.voucherDate ASC, v.voucherNo ASC")
    List<VoucherEntry> findByAccountAndDateRange(
            @Param("accountId") Long accountId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}

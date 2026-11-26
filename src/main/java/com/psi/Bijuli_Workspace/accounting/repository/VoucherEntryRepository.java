package com.psi.Bijuli_Workspace.accounting.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.accounting.dto.account.DebitCreditSum;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;

@Repository
public interface VoucherEntryRepository extends JpaRepository<VoucherEntry, Long> {

  boolean existsByAccountId(Long accountId);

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

  @Query("""
          SELECT new com.psi.Bijuli_Workspace.accounting.dto.account.DebitCreditSum(
              COALESCE(SUM(v.debit), 0),
              COALESCE(SUM(v.credit), 0)
          )
          FROM VoucherEntry v
          WHERE v.account.id = :accountId
            AND v.voucher.status = :status
            AND v.voucher.voucherDate BETWEEN :startDate AND :endDate
      """)
  DebitCreditSum sumDebitCreditByAccountAndDateRange(
      @Param("accountId") Long accountId,
      @Param("status") VoucherStatus status,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

  // Add this single method to your existing VoucherEntryRepository

  /**
   * Find all voucher entries for a specific account within date range
   * Returns entries sorted by voucher date and voucher number
   * Used for generating account ledgers and reports
   */
  @Query("""
          SELECT ve
          FROM VoucherEntry ve
          JOIN FETCH ve.voucher v
          WHERE ve.account = :account
          AND v.status = :status
          AND v.voucherDate BETWEEN :startDate AND :endDate
          ORDER BY v.voucherDate ASC, v.voucherNo ASC
      """)
  List<VoucherEntry> findByAccountAndVoucherStatusAndVoucherDateBetween(
      @Param("account") Account account,
      @Param("status") VoucherStatus status,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

}

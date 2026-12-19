package com.psi.Bijuli_Workspace.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.dto.reportdto.BalanceSummary;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByCustomerIdOrderByDateDesc(Long customerId);

    @Query(value = """
            SELECT balance
            FROM ledger_entry
            WHERE customer_id = :customerId
            ORDER BY id DESC
            LIMIT 1
            """, nativeQuery = true)
    BigDecimal findLatestBalance(@Param("customerId") Long customerId);

    // Find customers who made payments (have receipt numbers) in or after the
    // specified month
    @Query("SELECT DISTINCT l.customer.id FROM LedgerEntry l WHERE l.receiptNumber IS NOT NULL AND MONTH(l.date) >= :month AND YEAR(l.date) = YEAR(CURRENT_DATE)")
    List<Long> findCustomerIdsWithPaymentsInOrAfterMonth(@Param("month") Integer month);

    // Find the last payment (with receipt number) for a customer
    @Query("SELECT l FROM LedgerEntry l WHERE l.customer.id = :customerId AND l.receiptNumber IS NOT NULL ORDER BY l.id DESC LIMIT 1")
    LedgerEntry findLastPaymentByCustomerId(@Param("customerId") Long customerId);

    Optional<LedgerEntry> findByReceiptNumber(ReceiptNumber receiptNumber);

    @Query("SELECT le FROM LedgerEntry le WHERE le.receiptNumber = :receiptNumber AND le.credit > 0")
    Optional<LedgerEntry> findPaymentByReceiptNumber(@Param("receiptNumber") ReceiptNumber receiptNumber);

    @Query(value = """
                SELECT * FROM ledger_entry l
                WHERE l.customer_id = :customerId
                ORDER BY l.date DESC, l.id DESC
                LIMIT 3
            """, nativeQuery = true)
    List<LedgerEntry> getTop3Transaction(@Param("customerId") Long customerId);

    @Query(value = "SELECT * FROM ledger_entry le " +
            "WHERE le.customer_id = :customerId " +
            "AND EXTRACT(YEAR FROM le.date) = :year " +
            "ORDER BY le.date DESC " +
            "LIMIT 12", nativeQuery = true)
    List<LedgerEntry> getLedgerEntriesOfTheYear(@Param("customerId") Long customerId, @Param("year") int year);

    @Query(value = """
                SELECT * FROM ledger_entry le
                WHERE le.customer_id = :customerId
                ORDER BY le.date DESC, le.id DESC
            """, nativeQuery = true)
    List<LedgerEntry> getTop12LedgerEntries(@Param("customerId") Long customerId);

    Page<LedgerEntry> findByCustomerId(Long customerId, Pageable pageable);

    @Query(value = """
            SELECT le FROM LedgerEntry le JOIN FETCH le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
            ORDER BY le.date DESC, le.id DESC
            """, countQuery = """
            SELECT COUNT(le) FROM LedgerEntry le JOIN le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
            """)
    Page<LedgerEntry> findCustomerReceiptEntries(@Param("customerId") Long customerId, Pageable pageable);

    @Query(value = """
            SELECT le FROM LedgerEntry le JOIN FETCH le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date BETWEEN :startDate AND :endDate
            ORDER BY le.date DESC, le.id DESC
            """, countQuery = """
            SELECT COUNT(le) FROM LedgerEntry le JOIN le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date BETWEEN :startDate AND :endDate
            """)
    Page<LedgerEntry> findCustomerReceiptEntriesByDateBetween(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query(value = """
            SELECT le FROM LedgerEntry le JOIN FETCH le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date >= :startDate
            ORDER BY le.date DESC, le.id DESC
            """, countQuery = """
            SELECT COUNT(le) FROM LedgerEntry le JOIN le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date >= :startDate
            """)
    Page<LedgerEntry> findCustomerReceiptEntriesByDateGreaterThanEqual(
            @Param("customerId") Long customerId,
            @Param("startDate") LocalDateTime startDate,
            Pageable pageable);

    @Query(value = """
            SELECT le FROM LedgerEntry le JOIN FETCH le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date <= :endDate
            ORDER BY le.date DESC, le.id DESC
            """, countQuery = """
            SELECT COUNT(le) FROM LedgerEntry le JOIN le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
              AND le.date <= :endDate
            """)
    Page<LedgerEntry> findCustomerReceiptEntriesByDateLessThanEqual(
            @Param("customerId") Long customerId,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(le.credit), 0) FROM LedgerEntry le JOIN le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
            AND le.date >= :since
            """)
    BigDecimal sumCustomerPaymentsSince(@Param("customerId") Long customerId,
            @Param("since") LocalDateTime since);

    @Query("""
            SELECT le FROM LedgerEntry le JOIN FETCH le.receiptNumber rn
            WHERE le.customer.id = :customerId AND rn.cancelled = false AND le.credit > 0
            ORDER BY le.date DESC, le.id DESC
            LIMIT 1
            """)
    Optional<LedgerEntry> findLatestCustomerReceiptEntry(@Param("customerId") Long customerId);

    Page<LedgerEntry> findByCustomerIdAndDateBetween(
            Long customerId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    Page<LedgerEntry> findByCustomerIdAndDateGreaterThanEqual(
            Long customerId,
            LocalDateTime startDate,
            Pageable pageable);

    Page<LedgerEntry> findByCustomerIdAndDateLessThanEqual(
            Long customerId,
            LocalDateTime endDate,
            Pageable pageable);

    @Query(value = """
            SELECT
                SUM(CASE WHEN balance > 0 THEN balance ELSE 0 END) AS positive_balance,
                SUM(CASE WHEN balance < 0 THEN balance ELSE 0 END) AS negative_balance
            FROM (
                SELECT DISTINCT ON (customer_id) balance
                FROM ledger_entry
                ORDER BY customer_id, id DESC
            ) le
            """, nativeQuery = true)
    BalanceSummary getSumOfPositiveAndNegativeBalance();

    List<LedgerEntry> findByCreditGreaterThanAndDateBetween(BigDecimal creditThreshold, LocalDateTime start,
            LocalDateTime end);

    @Query(value = "SELECT * FROM ledger_entry WHERE charge_id = :chargeId", nativeQuery = true)
    List<LedgerEntry> findByChargeId(@Param("chargeId") Long chargeId);

    @Query(value = """
            SELECT
                entry_by,
                SUM(credit) AS total_amount
            FROM
                ledger_entry
            WHERE
                date BETWEEN :startDate AND :endDate
                AND credit > 0
                AND receipt_number_id IS NOT NULL
            GROUP BY
                entry_by
            """, nativeQuery = true)
    List<Object[]> findPaymentsByAdministrativeChargeAndDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Find all ledger entries's credit sum with receipt_number_id filtered by
    // isCancelled = false within a date range
    @Query(value = """
            SELECT
                DATE(le.date) AS transaction_date,
                SUM(le.credit) AS total_amount
            FROM
                ledger_entry le
            JOIN
                receipt_number rn ON le.receipt_number_id = rn.id
            WHERE
                le.date BETWEEN :startDate AND :endDate
                AND le.receipt_number_id IS NOT NULL
                AND rn.cancelled = false
            GROUP BY
                DATE(le.date)
            ORDER BY
                transaction_date
            """, nativeQuery = true)
    List<Object[]> getDailyCreditSumGroupedByDateInRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    Optional<LedgerEntry> findByReceiptNumberAndCreditGreaterThan(ReceiptNumber receiptNumber, BigDecimal value);

    Optional<LedgerEntry> findFirstByChargeAndDebitGreaterThanOrderByDateAscIdAsc(Charge charge, BigDecimal value);

    Optional<LedgerEntry> findFirstByReceiptNumberAndCreditGreaterThanOrderByDateAscIdAsc(ReceiptNumber receiptNumber,
            BigDecimal value);

    /**
     * Returns customer IDs whose latest ledger balance is positive (they owe money)
     */
    @Query(value = """
            SELECT customer_id
            FROM (
                SELECT DISTINCT ON (customer_id) customer_id, balance
                FROM ledger_entry
                ORDER BY customer_id, id DESC
            ) latest
            WHERE balance > 0
            """, nativeQuery = true)
    List<Long> findCustomerIdsWithPositiveBalance();

    /**
     * Batch fetch latest ledger balances for multiple customers
     * Returns: [customerId, balance]
     */
    @Query(value = """
            SELECT DISTINCT ON (le.customer_id)
                le.customer_id,
                le.balance
            FROM ledger_entry le
            WHERE le.customer_id IN :customerIds
            ORDER BY le.customer_id, le.id DESC
            """, nativeQuery = true)
    List<Object[]> findLatestBalancesByCustomerIds(@Param("customerIds") List<Long> customerIds);

    @Query("""
            SELECT le.customer.id, MAX(le.date)
            FROM LedgerEntry le
            WHERE le.customer.id IN :customerIds
            AND le.receiptNumber IS NOT NULL
            GROUP BY le.customer.id
            """)
    List<Object[]> findLastPaymentDatesByCustomerIds(@Param("customerIds") List<Long> customerIds);

    @Query(value = """
            WITH customer_summary AS (
                SELECT
                    le.customer_id,
                    MAX(CASE WHEN le.credit IS NOT NULL AND le.credit > 0 THEN le.date END) as last_payment_date,
                    (SELECT le2.balance
                     FROM ledger_entry le2
                     WHERE le2.customer_id = le.customer_id
                     ORDER BY le2.id DESC
                     LIMIT 1) as current_balance
                FROM ledger_entry le
                GROUP BY le.customer_id
            )
            SELECT
                c.customer_no,
                c.customers_name_english,
                c.mobile_number,
                c.address_english,
                COALESCE(cs.current_balance, 0) as balance,
                EXTRACT(YEAR FROM AGE(CURRENT_TIMESTAMP, cs.last_payment_date)) * 12 +
                EXTRACT(MONTH FROM AGE(CURRENT_TIMESTAMP, cs.last_payment_date)) as overdue_months
            FROM customer c
            INNER JOIN customer_summary cs ON cs.customer_id = c.id
            WHERE cs.last_payment_date < (CURRENT_TIMESTAMP - CAST(:monthsAgo || ' months' AS INTERVAL))
                AND cs.current_balance > 0
            ORDER BY cs.current_balance DESC
            """, countQuery = """
            WITH customer_summary AS (
                SELECT
                    le.customer_id,
                    MAX(CASE WHEN le.credit IS NOT NULL AND le.credit > 0 THEN le.date END) as last_payment_date,
                    (SELECT le2.balance
                     FROM ledger_entry le2
                     WHERE le2.customer_id = le.customer_id
                     ORDER BY le2.id DESC
                     LIMIT 1) as current_balance
                FROM ledger_entry le
                GROUP BY le.customer_id
            )
            SELECT COUNT(*)
            FROM customer c
            INNER JOIN customer_summary cs ON cs.customer_id = c.id
            WHERE cs.last_payment_date < (CURRENT_TIMESTAMP - CAST(:monthsAgo || ' months' AS INTERVAL))
                AND cs.current_balance > 0
            """, nativeQuery = true)
    Page<Object[]> findCustomersWhoHaveNotPaidSinceMonths(@Param("monthsAgo") int monthsAgo, Pageable pageable);

    @Query("""
                SELECT le
                FROM LedgerEntry le
                JOIN FETCH le.receiptNumber rn
                JOIN FETCH le.customer
                WHERE le.credit > 0
                  AND rn IS NOT NULL
                  AND rn.cancelled = false
                  AND le.date BETWEEN :start AND :end
            """)
    List<LedgerEntry> findPaymentLedgerEntriesByReceiptInRange(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

}

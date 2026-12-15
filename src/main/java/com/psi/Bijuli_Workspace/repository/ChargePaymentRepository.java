package com.psi.Bijuli_Workspace.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.dto.reportdto.DailyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MiniReportDTO;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;

@Repository
public interface ChargePaymentRepository extends JpaRepository<ChargePayment, Long> {
    List<ChargePayment> findByDiscount(Discount discount);

    @Query(value = """
            SELECT EXISTS (
                SELECT 1 FROM charge_payment cp
                JOIN charge c ON c.id = cp.charge_id
                JOIN ledger_entry le ON le.charge_id = c.id
                WHERE c.customer_id = :customerId
                  AND c.cancelled = false AND cp.cancelled = false
                  AND cp.receipt_number_id IS NULL AND cp.discount_id IS NULL
                  AND cp.paid_date >= :after
                  AND le.debit > 0 AND le.credit > 0
            )
            """, nativeQuery = true)
    boolean hasUnattributedAdvancePaymentAfter(@Param("customerId") Long customerId,
            @Param("after") java.time.LocalDateTime after);

    @Query("""
            SELECT cp FROM ChargePayment cp
            WHERE cp.charge.id = :chargeId AND cp.discount IS NOT NULL AND cp.cancelled = false
            """)
    List<ChargePayment> findActiveDiscountAllocationsOnCharge(@Param("chargeId") Long chargeId);
    List<ChargePayment> findByReceiptNumber(ReceiptNumber receiptNumber);

    @Query("SELECT cp FROM ChargePayment cp WHERE cp.charge.id = :chargeId")
    List<ChargePayment> findByChargeId(@Param("chargeId") Long chargeId);

    // find charge payments and group and sum by receipt number prefix RX-HA- within
    // date range provided
    @Query(value = "SELECT MIN(r.name), MAX(r.name), SUM(cp.amount) " +
            "FROM charge_payment cp " +
            "JOIN receipt_number r ON cp.receipt_number_id = r.id " +
            "WHERE cp.paid_date BETWEEN :startDate AND :endDate " +
            "GROUP BY LEFT(r.name, 6)", nativeQuery = true)
    List<Object[]> findPaymentsByReceiptPrefixAndDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query(value = """
                SELECT
                    DATE(cp.paid_date) as date,
                    COALESCE(SUM(CASE WHEN c.charge_type = 'M' THEN cp.amount END), 0) as tariff,
                    COALESCE(SUM(CASE WHEN c.charge_type = 'A' THEN cp.amount END), 0) as administrativeCharge,
                    COALESCE(SUM(CASE WHEN c.charge_type = 'P' THEN cp.amount END), 0) as penaltyCharge,
                    SUM(cp.amount) as total
                FROM
                    charge_payment cp
                JOIN
                    charge c ON cp.charge_id = c.id
                WHERE
                    cp.paid_date >= :startDate AND cp.paid_date < :endDate + INTERVAL '1 day'
                    AND cp.cancelled = false
                GROUP BY
                    DATE(cp.paid_date)
            """, nativeQuery = true)
    List<MiniReportDTO> findDailyChargeSummary(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query(value = "SELECT " +
            "cust.customer_no as customerId, " +
            "cust.customers_name_english as customerName, " +
            "TO_CHAR(cp.paid_date, 'HH24:MI') as paymentTime, " +
            "SUM(CASE WHEN c.charge_type = 'A' THEN cp.amount ELSE 0 END) as administrativeAmount, " +
            "SUM(CASE WHEN c.charge_type = 'P' THEN cp.amount ELSE 0 END) as penaltyAmount, " +
            "SUM(CASE WHEN c.charge_type = 'M' THEN cp.amount ELSE 0 END) as meterReadingAmount " +
            "FROM charge_payment cp " +
            "JOIN charge c ON cp.charge_id = c.id " +
            "JOIN customer cust ON c.customer_id = cust.id " +
            "WHERE DATE(cp.paid_date) = :date " +
            "GROUP BY cust.customer_no, cust.customers_name_english, TO_CHAR(cp.paid_date, 'HH24:MI') " +
            "ORDER BY TO_CHAR(cp.paid_date, 'HH24:MI')", nativeQuery = true)
    List<DailyReportDTO> findCustomerTimePaymentsForDay(@Param("date") LocalDate date);

    // this query is used to get monthly summaries like sum of administrative
    // charge, penalty charge and tariff charge of that month it receives the
    // List<MonthRange> in reportdto and give that summary
    // month range has start date and end date of that month in AD and there are 12
    // month ranges in the year

    @Query(value = """
            SELECT
                SUM(cp.amount) AS amount,
                ac.description AS description
            FROM
                charge_payment cp
            JOIN
                charge c ON cp.charge_id = c.id
            JOIN
                administrative_charge ac ON c.id = ac.id
            WHERE
                c.charge_type = 'A'
                AND DATE(cp.paid_date) BETWEEN :startDate AND :endDate
                AND cp.cancelled = false
            GROUP BY
                ac.description
            ORDER BY
                ac.description
            """, nativeQuery = true)
    List<IndividualAdminChargesDTO> findIndividualAdministrativeCharges(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT COALESCE(SUM(cp.amount), 0)
            FROM ChargePayment cp
            WHERE cp.charge.id = :chargeId
            AND cp.cancelled = false
            """)
    BigDecimal sumPaidAmount(@Param("chargeId") Long chargeId);

    @Query("""
            SELECT cp
            FROM ChargePayment cp
            JOIN FETCH cp.charge c
            JOIN FETCH cp.receiptNumber rn
            WHERE rn IN :receiptNumbers
            """)
    List<ChargePayment> findByReceiptNumberIn(@Param("receiptNumbers") List<ReceiptNumber> receiptNumbers);

    /**
     * Batch fetch sum of paid amounts for multiple charges in a single query
     * Returns a list of Object[] where:
     * - Object[0] = chargeId (Long)
     * - Object[1] = sum of amounts (BigDecimal)
     */
    @Query("""
            SELECT cp.charge.id, COALESCE(SUM(cp.amount), 0)
            FROM ChargePayment cp
            WHERE cp.charge.id IN :chargeIds
            AND cp.cancelled = false
            GROUP BY cp.charge.id
            """)
    List<Object[]> sumPaidAmountsBatch(@Param("chargeIds") List<Long> chargeIds);
}

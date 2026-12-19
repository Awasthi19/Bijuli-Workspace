package com.psi.Bijuli_Workspace.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.dto.reportdto.CancelledChargeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledReceiptDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportRow;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentMethodReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentRawDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyChargeReport;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReceiptDetailDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.model.Charge;

@Repository
public interface ChargeReportRepository extends JpaRepository<Charge, Long> {

    /**
     * Customer-wise billed report.
     *
     * Charges and receipts are recognized as they existed at the end of the
     * requested period. This is important for historical reports: cancelling a
     * charge or receipt after a period has closed must not rewrite that period.
     * Reversals and non-cash ledger credits are folded into the existing report
     * columns as signed period activity. No extra reconciliation column is
     * required by the API.
     */
    @Query(value = """
            WITH opening_balance AS (
                SELECT DISTINCT ON (le.customer_id)
                    le.customer_id,
                    le.balance
                FROM ledger_entry le
                WHERE le.date < :startDate
                ORDER BY le.customer_id, le.date DESC, le.id DESC
            ),
            current_charges AS (
                SELECT
                    c.customer_id,
                    SUM(CASE WHEN c.charge_type = 'M' THEN m.consumption_units ELSE NULL END) AS consumption_units,
                    SUM(CASE WHEN c.charge_type = 'M' THEN c.amount ELSE 0 END) AS tariff_charged,
                    SUM(CASE WHEN c.charge_type = 'P' THEN c.amount ELSE 0 END) AS penalty_charged,
                    SUM(CASE WHEN c.charge_type = 'A' THEN c.amount ELSE 0 END) AS administrative_charges
                FROM charge c
                LEFT JOIN meter_reading_charge m ON m.id = c.id
                WHERE c.created_date >= :startDate
                  AND c.created_date < :endDateExclusive
                  AND (c.cancelled = false OR c.cancelled_date >= :endDateExclusive)
                  AND (c.charge_type <> 'M'
                       OR m.invoice_cancelled = false
                       OR c.cancelled_date >= :endDateExclusive)
                GROUP BY c.customer_id
            ),
            opening_charge_reversals AS (
                SELECT
                    c.customer_id,
                    SUM(CASE WHEN c.charge_type = 'M' THEN le.debit - le.credit ELSE 0 END) AS tariff_reversed,
                    SUM(CASE WHEN c.charge_type = 'P' THEN le.debit - le.credit ELSE 0 END) AS penalty_reversed,
                    SUM(CASE WHEN c.charge_type = 'A' THEN le.debit - le.credit ELSE 0 END) AS administrative_reversed
                FROM charge c
                JOIN ledger_entry le ON le.charge_id = c.id
                WHERE c.created_date < :startDate
                  AND c.cancelled_date >= :startDate
                  AND c.cancelled_date < :endDateExclusive
                  AND le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.date >= c.cancelled_date
                GROUP BY c.customer_id
            ),
            period_collections AS (
                SELECT
                    le.customer_id,
                    STRING_AGG(DISTINCT rn.name, ', ' ORDER BY rn.name) AS receipt_no,
                    SUM(le.credit) AS collected
                FROM ledger_entry le
                JOIN receipt_number rn ON rn.id = le.receipt_number_id
                WHERE le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.receipt_number_id IS NOT NULL
                  AND (rn.cancelled = false OR rn.cancelled_date >= :endDateExclusive)
                  AND le.credit > 0
                GROUP BY le.customer_id
            ),
            opening_receipt_reversals AS (
                SELECT
                    le.customer_id,
                    SUM(le.debit - le.credit) AS reversed_collection
                FROM receipt_number rn
                JOIN ledger_entry le ON le.receipt_number_id = rn.id
                WHERE rn.cancelled_date >= :startDate
                  AND rn.cancelled_date < :endDateExclusive
                  AND le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.date >= rn.cancelled_date
                  AND EXISTS (
                      SELECT 1
                      FROM ledger_entry original_payment
                      WHERE original_payment.receipt_number_id = rn.id
                        AND original_payment.credit > 0
                        AND original_payment.date < :startDate
                  )
                GROUP BY le.customer_id
            ),
            discount_adjustments AS (
                SELECT
                    le.customer_id,
                    SUM(le.debit - le.credit) AS adjustment
                FROM ledger_entry le
                JOIN discount d ON le.id IN (d.ledger_entry_id, d.reversal_ledger_entry_id)
                WHERE le.date >= :startDate
                  AND le.date < :endDateExclusive
                GROUP BY le.customer_id
            ),
            unlinked_adjustments AS (
                SELECT
                    le.customer_id,
                    SUM(le.debit - le.credit) AS adjustment
                FROM ledger_entry le
                LEFT JOIN discount d ON le.id IN (d.ledger_entry_id, d.reversal_ledger_entry_id)
                WHERE le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.charge_id IS NULL
                  AND le.receipt_number_id IS NULL
                  AND d.id IS NULL
                  -- Legacy charge reversals may not have a charge_id.
                  -- They are already neutralized by the current-period charge.
                  AND COALESCE(le.credit, 0) >= 0
                GROUP BY le.customer_id
            ),
            closing_balance AS (
                SELECT DISTINCT ON (le.customer_id)
                    le.customer_id,
                    le.balance
                FROM ledger_entry le
                WHERE le.date < :endDateExclusive
                ORDER BY le.customer_id, le.date DESC, le.id DESC
            ),
            report_totals AS (
                SELECT
                    cust.id AS customer_id,
                    cust.customer_no AS customer_number,
                    cust.customers_name_english AS customer_name,
                    pc.receipt_no AS receipt_no,
                    cc.consumption_units AS consumption_units,
                    COALESCE(ob.balance, 0) AS previous_due,
                    COALESCE(cc.tariff_charged, 0) + COALESCE(ocr.tariff_reversed, 0) AS tariff_charged,
                    COALESCE(cc.penalty_charged, 0) + COALESCE(ocr.penalty_reversed, 0) AS penalty_charged,
                    COALESCE(cc.administrative_charges, 0)
                        + COALESCE(ocr.administrative_reversed, 0)
                        + COALESCE(da.adjustment, 0)
                        + COALESCE(ua.adjustment, 0) AS administrative_charges,
                    COALESCE(pc.collected, 0) - COALESCE(orr.reversed_collection, 0) AS collected,
                    COALESCE(cb.balance, 0) AS closing_due
                FROM customer cust
                LEFT JOIN opening_balance ob ON ob.customer_id = cust.id
                LEFT JOIN current_charges cc ON cc.customer_id = cust.id
                LEFT JOIN opening_charge_reversals ocr ON ocr.customer_id = cust.id
                LEFT JOIN period_collections pc ON pc.customer_id = cust.id
                LEFT JOIN opening_receipt_reversals orr ON orr.customer_id = cust.id
                LEFT JOIN discount_adjustments da ON da.customer_id = cust.id
                LEFT JOIN unlinked_adjustments ua ON ua.customer_id = cust.id
                LEFT JOIN closing_balance cb ON cb.customer_id = cust.id
            )
            SELECT
                customer_id,
                customer_number,
                customer_name,
                receipt_no,
                consumption_units,
                previous_due,
                tariff_charged,
                penalty_charged,
                administrative_charges,
                previous_due + tariff_charged + penalty_charged + administrative_charges AS total_receivable,
                collected,
                closing_due
            FROM report_totals
            ORDER BY customer_number, customer_id
            """, nativeQuery = true)
    List<ChargedReportRow> getChargedReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDateExclusive") LocalDate endDateExclusive);

    @Query(value = """
            SELECT SUM(amount) AS amount, description
            FROM (
                SELECT
                    SUM(c.amount) AS amount,
                    ac.description AS description
                FROM charge c
                JOIN administrative_charge ac ON ac.id = c.id
                WHERE c.charge_type = 'A'
                  AND c.created_date >= :startDate
                  AND c.created_date < :endDateExclusive
                  AND (c.cancelled = false OR c.cancelled_date >= :endDateExclusive)
                GROUP BY ac.description

                UNION ALL

                SELECT
                    SUM(le.debit - le.credit) AS amount,
                    'Miscellaneous charge reversal / income adjustment' AS description
                FROM charge c
                JOIN ledger_entry le ON le.charge_id = c.id
                WHERE c.charge_type = 'A'
                  AND c.created_date < :startDate
                  AND c.cancelled_date >= :startDate
                  AND c.cancelled_date < :endDateExclusive
                  AND le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.date >= c.cancelled_date
                HAVING COUNT(*) > 0

                UNION ALL

                SELECT
                    SUM(le.debit - le.credit) AS amount,
                    'Discount adjustment' AS description
                FROM ledger_entry le
                JOIN discount d ON le.id IN (d.ledger_entry_id, d.reversal_ledger_entry_id)
                WHERE le.date >= :startDate
                  AND le.date < :endDateExclusive
                HAVING COUNT(*) > 0

                UNION ALL

                SELECT
                    SUM(le.debit - le.credit) AS amount,
                    'Other receivable adjustment' AS description
                FROM ledger_entry le
                LEFT JOIN discount d ON le.id IN (d.ledger_entry_id, d.reversal_ledger_entry_id)
                WHERE le.date >= :startDate
                  AND le.date < :endDateExclusive
                  AND le.charge_id IS NULL
                  AND le.receipt_number_id IS NULL
                  AND d.id IS NULL
                  AND COALESCE(le.credit, 0) >= 0
                HAVING COUNT(*) > 0
            ) activity
            GROUP BY description
            ORDER BY description
            """, nativeQuery = true)
    List<IndividualAdminChargesDTO> findBilledAdministrativeCharges(
            @Param("startDate") LocalDate startDate,
            @Param("endDateExclusive") LocalDate endDateExclusive);

    /**
     * Optimized query to get charge summary with advance payments calculation
     * 
     * @param startDate starting date for report range
     * @param endDate   ending date for report range
     * @return List of DailyChargeReport containing charge breakdowns and advance
     *         payments including previous advance payments
     */
    @Query(value = """
            WITH date_range AS (
                SELECT DISTINCT DATE(transaction_date) AS date
                FROM (
                    SELECT cp.paid_date AS transaction_date
                    FROM charge_payment cp
                    WHERE cp.paid_date >= :startDate AND cp.paid_date <= DATE(:endDate) + INTERVAL '1 day'
                    UNION
                    SELECT le.date AS transaction_date
                    FROM ledger_entry le
                    WHERE le.date >= :startDate AND le.date <= DATE(:endDate) + INTERVAL '1 day'
                ) all_dates
            ),

            charge_data AS (
                SELECT
                    DATE(cp.paid_date) AS date,
                    SUM(CASE WHEN cp.receipt_number_id IS NULL AND cp.cancelled = false
                         THEN cp.amount ELSE 0 END) AS prev_advance_payment,
                    SUM(CASE WHEN cp.receipt_number_id IS NOT NULL AND cp.cancelled = false
                         AND m.invoice_cancelled = false
                         AND c.charge_type = 'M'
                         THEN cp.amount ELSE 0 END) AS tariff,
                    SUM(CASE WHEN cp.receipt_number_id IS NOT NULL AND cp.cancelled = false
                         AND m.invoice_cancelled = false
                         AND c.charge_type = 'M'
                         THEN cp.amount * COALESCE(v.vat_amount, 0) / NULLIF(c.amount, 0) ELSE 0 END) AS vat_collected,
                    SUM(CASE WHEN cp.receipt_number_id IS NOT NULL AND cp.cancelled = false AND c.charge_type = 'A'
                         THEN cp.amount ELSE 0 END) AS administrative,
                    SUM(CASE WHEN cp.receipt_number_id IS NOT NULL AND cp.cancelled = false AND c.charge_type = 'P'
                         THEN cp.amount ELSE 0 END) AS penalty
                FROM charge_payment cp
                LEFT JOIN charge c ON cp.charge_id = c.id
                LEFT JOIN meter_reading_charge m ON m.id = c.id
                LEFT JOIN vat v ON v.charge_id = c.id
                WHERE cp.paid_date >= :startDate AND cp.paid_date <= DATE(:endDate) + INTERVAL '1 day'
                GROUP BY DATE(cp.paid_date)
            ),

            credit_data AS (
                SELECT
                    DATE(le.date) AS date,
                    SUM(le.credit) AS total_credits
                FROM ledger_entry le
                JOIN receipt_number rn ON le.receipt_number_id = rn.id
                WHERE le.date >= :startDate AND le.date <= DATE(:endDate) + INTERVAL '1 day'
                  AND le.receipt_number_id IS NOT NULL
                  AND rn.cancelled = false
                GROUP BY DATE(le.date)
            )

            SELECT
                dr.date AS transaction_date,
                COALESCE(SUM(cd.tariff), 0) - COALESCE(SUM(cd.vat_collected), 0) AS tariff,
                COALESCE(SUM(cd.vat_collected), 0) AS vat_collected,
                COALESCE(SUM(cd.administrative), 0) AS administrative_charge,
                COALESCE(SUM(cd.penalty), 0) AS penalty_charge,
                COALESCE(SUM(cd.tariff), 0) + COALESCE(SUM(cd.administrative), 0) + COALESCE(SUM(cd.penalty), 0) AS total_charges,
                COALESCE(SUM(cd.prev_advance_payment), 0) AS prev_advance_payment,
                COALESCE(SUM(cd.tariff), 0) + COALESCE(SUM(cd.administrative), 0) + COALESCE(SUM(cd.penalty), 0) +
                    COALESCE(SUM(cd.prev_advance_payment), 0) AS total_charges_with_prev_advance,
                COALESCE(cr.total_credits, 0) AS total_credits
            FROM date_range dr
            LEFT JOIN charge_data cd ON dr.date = cd.date
            LEFT JOIN credit_data cr ON dr.date = cr.date
            GROUP BY dr.date, cr.total_credits
            ORDER BY dr.date
            """, nativeQuery = true)
    List<DailyChargeReport> getDailySummaryWithAdvancePayments(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find all charges that were either cancelled or paid within the given date
     * range
     * 
     * @param startDate starting date for the range
     * @param endDate   ending date for the range
     * @return List of CancelledChargeDTO
     */
    @Query(value = """
            SELECT
                c.id AS charge_id,
                c.charge_type AS charge_type,
                c.amount AS charge_amount,
                cust.id AS customer_id,
                cust.customers_name_english AS customer_name,
                c.paid_date AS paid_date,
                c.cancelled_date AS cancelled_date,
                CASE
                    WHEN c.charge_type = 'M' THEN 'Tariff'
                    WHEN c.charge_type = 'A' THEN 'Administrative'
                    WHEN c.charge_type = 'P' THEN 'Penalty'
                    ELSE 'Other'
                END AS charge_type_description
            FROM charge c
            JOIN customer cust ON c.customer_id = cust.id
            WHERE
                c.cancelled = true
                AND (
                    (c.cancelled_date >= :startDate AND c.cancelled_date <= DATE(:endDate) + INTERVAL '1 day')
                    OR (c.paid_date >= :startDate AND c.paid_date <= DATE(:endDate) + INTERVAL '1 day')
                )
            ORDER BY
                COALESCE(c.cancelled_date, c.paid_date)
            """, nativeQuery = true)
    List<CancelledChargeDTO> findChargesInDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query(value = """
            SELECT
                c.id AS charge_id,
                m.invoice_number AS invoice_number,
                c.amount AS invoice_total,
                cust.id AS customer_id,
                cust.customers_name_english AS customer_name,
                c.cancelled_date AS cancelled_date,
                'CANCELLED' AS status
            FROM charge c
            JOIN meter_reading_charge m ON c.id = m.id
            JOIN customer cust ON c.customer_id = cust.id
            WHERE m.invoice_cancelled = true
              AND m.invoice_number IS NOT NULL
              AND TRIM(m.invoice_number) <> ''
              AND c.cancelled_date >= :startDate
              AND c.cancelled_date < DATE(:endDate) + INTERVAL '1 day'
            ORDER BY c.cancelled_date DESC, c.id DESC
            """, nativeQuery = true)
    List<CancelledInvoiceDTO> findCancelledInvoices(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find all receipts that were cancelled within the given date range
     * 
     * @param startDate starting date for the range
     * @param endDate   ending date for the range
     * @return List of CancelledReceiptDTO
     */
    @Query(value = """
            SELECT
                rn.id AS receipt_id,
                rn.name AS receipt_name,
                MIN(original_payment.date) AS original_date,
                rn.cancelled_date AS cancelled_date,
                cust.id AS customer_id,
                cust.customer_no AS customer_no,
                cust.customers_name_english AS customer_name,
                SUM(original_payment.credit) AS total_credited_amount
            FROM
                receipt_number rn
            JOIN
                ledger_entry original_payment
                    ON rn.id = original_payment.receipt_number_id
                   AND original_payment.credit > 0
                   AND original_payment.date < :startDate
            JOIN
                customer cust ON original_payment.customer_id = cust.id
            WHERE
                rn.cancelled = true
                AND rn.cancelled_date >= :startDate
                AND rn.cancelled_date < DATE(:endDate) + INTERVAL '1 day'
            GROUP BY
                rn.id, rn.name, rn.cancelled_date, cust.id,
                cust.customer_no, cust.customers_name_english
            ORDER BY
                rn.cancelled_date
            """, nativeQuery = true)
    List<CancelledReceiptDTO> findCancelledReceipts(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Collector receipts issued during the period.
     *
     * This is the original general-report behavior: cancelled receipts are
     * excluded, but cancellation reversals are not netted into collector
     * totals.
     */
    @Query(value = """
            SELECT
                le.entry_by AS collector,
                SUBSTRING(rn.name, 2, 1) AS payment_prefix,
                SUM(le.credit) AS amount,
                MIN(rn.name) AS min_receipt,
                MAX(rn.name) AS max_receipt
            FROM ledger_entry le
            JOIN receipt_number rn ON le.receipt_number_id = rn.id
            WHERE le.date >= :startDate
              AND le.date < DATE(:endDate) + INTERVAL '1 day'
              AND le.receipt_number_id IS NOT NULL
              AND rn.cancelled = false
            GROUP BY le.entry_by, SUBSTRING(rn.name, 2, 1)
            ORDER BY le.entry_by, SUBSTRING(rn.name, 2, 1)
            """, nativeQuery = true)
    List<CollectorPaymentRawDTO> getCollectorPaymentMethodRaw(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Collector activity including cancellation reversals.
     *
     * This is intentionally used by the customer-wise billed report, where
     * current-period collection activity must reconcile with the ledger.
     */
    @Query(value = """
            WITH collection_activity AS (
                SELECT
                    le.entry_by AS collector,
                    SUBSTRING(rn.name, 2, 1) AS payment_prefix,
                    le.credit AS amount,
                    rn.name AS receipt_name
                FROM ledger_entry le
                JOIN receipt_number rn ON le.receipt_number_id = rn.id
                WHERE le.date >= :startDate
                  AND le.date < DATE(:endDate) + INTERVAL '1 day'
                  AND (rn.cancelled = false
                       OR rn.cancelled_date >= DATE(:endDate) + INTERVAL '1 day')

                UNION ALL

                SELECT
                    le.entry_by AS collector,
                    SUBSTRING(rn.name, 2, 1) AS payment_prefix,
                    -(le.debit - le.credit) AS amount,
                    rn.name AS receipt_name
                FROM receipt_number rn
                JOIN ledger_entry le ON le.receipt_number_id = rn.id
                WHERE rn.cancelled_date >= :startDate
                  AND rn.cancelled_date < DATE(:endDate) + INTERVAL '1 day'
                  AND le.date >= :startDate
                  AND le.date < DATE(:endDate) + INTERVAL '1 day'
                  AND le.date >= rn.cancelled_date
                  AND EXISTS (
                      SELECT 1
                      FROM ledger_entry original_payment
                      WHERE original_payment.receipt_number_id = rn.id
                        AND original_payment.credit > 0
                        AND original_payment.date < :startDate
                  )
            )
            SELECT
                collector,
                payment_prefix,
                SUM(amount) AS amount,
                MIN(receipt_name) AS min_receipt,
                MAX(receipt_name) AS max_receipt
            FROM collection_activity
            GROUP BY collector, payment_prefix
            ORDER BY collector, payment_prefix
            """, nativeQuery = true)
    List<CollectorPaymentRawDTO> getCollectorPaymentMethodRawWithReversals(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find collector payment method summary for the given date range
     * 
     * @param startDate starting date for the range
     * @param endDate   ending date for the range
     * @return List of CollectorPaymentMethodReportDTO
     */
    @Query(value = """
            SELECT
                le.entry_by AS collector,
                SUM(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'C' THEN le.credit ELSE 0 END) AS cash_amount,
                MIN(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'C' THEN rn.name ELSE NULL END) AS cash_min_receipt,
                MAX(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'C' THEN rn.name ELSE NULL END) AS cash_max_receipt,
                SUM(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'N' THEN le.credit ELSE 0 END) AS nepal_pay_amount,
                MIN(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'N' THEN rn.name ELSE NULL END) AS nepal_pay_min_receipt,
                MAX(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'N' THEN rn.name ELSE NULL END) AS nepal_pay_max_receipt,
                SUM(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'W' THEN le.credit ELSE 0 END) AS wallet_amount,
                MIN(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'W' THEN rn.name ELSE NULL END) AS wallet_min_receipt,
                MAX(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'W' THEN rn.name ELSE NULL END) AS wallet_max_receipt,
                SUM(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'B' THEN le.credit ELSE 0 END) AS bank_amount,
                MIN(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'B' THEN rn.name ELSE NULL END) AS bank_min_receipt,
                MAX(CASE WHEN SUBSTRING(rn.name, 2, 1) = 'B' THEN rn.name ELSE NULL END) AS bank_max_receipt,
                SUM(le.credit) AS total_amount
            FROM
                ledger_entry le
            JOIN
                receipt_number rn ON le.receipt_number_id = rn.id
            WHERE
                le.date >= :startDate
                AND le.date <= DATE(:endDate) + INTERVAL '1 day'
                AND le.receipt_number_id IS NOT NULL
                AND rn.cancelled = false
            GROUP BY
                le.entry_by
            ORDER BY
                le.entry_by
            """, nativeQuery = true)
    List<CollectorPaymentMethodReportDTO> getCollectorPaymentMethodSummary(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find individual administrative charges within the given date range
     * 
     * @param startDate starting date for the range
     * @param endDate   ending date for the range
     * @return List of IndividualAdminChargesDTO
     */
    // @Query(value = """
    // SELECT
    // SUM(cp.amount) AS amount,
    // ac.description AS description
    // FROM
    // charge_payment cp
    // JOIN
    // charge c ON cp.charge_id = c.id
    // JOIN
    // administrative_charge ac ON c.id = ac.id
    // WHERE
    // c.charge_type = 'A'
    // AND cp.paid_date >= :startDate
    // AND cp.paid_date <= DATE(:endDate) + INTERVAL '1 day'
    // AND cp.cancelled = false
    // GROUP BY
    // ac.description
    // ORDER BY
    // ac.description
    // """, nativeQuery = true)
    // List<IndividualAdminChargesDTO> findIndividualAdministrativeCharges(
    // @Param("startDate") LocalDate startDate,
    // @Param("endDate") LocalDate endDate);

    /**
     * Find individual administrative charges within the given date range
     * 
     * @param startDate starting date for the range
     * @param endDate   ending date for the range
     * @return List of IndividualAdminChargesDTO
     */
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
                AND cp.paid_date >= :startDate
                AND cp.paid_date <= DATE(:endDate) + INTERVAL '1 day'
                AND cp.cancelled = false
                AND cp.receipt_number_id IS NOT NULL
            GROUP BY
                ac.description
            ORDER BY
                ac.description
            """, nativeQuery = true)
    List<IndividualAdminChargesDTO> findIndividualAdministrativeCharges(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Simplified query to get basic receipt information for a specific date
     * 
     * @param reportDate the date for which to retrieve receipt information
     * @return List of simplified receipt details for the specified date
     */
    /**
     * Simplified query to get basic receipt information for a specific date
     *
     * @param reportDate the date for which to retrieve receipt information
     * @return List of simplified receipt details for the specified date
     */
    @Query(value = """
            SELECT
                rn.name AS receipt_number,
                TO_CHAR(le.date, 'YYYY-MM-DD HH24:MI:SS') AS receipt_date,
                COALESCE(le.credit, 0) AS credit_amount,
                le.entry_by AS entry_by,
                c.customer_no AS customer_no,
                c.customers_name_english AS customer_name_english

            FROM receipt_number rn
            JOIN ledger_entry le ON rn.id = le.receipt_number_id
            JOIN customer c ON le.customer_id = c.id

            WHERE
                le.date >= :reportDate
                AND le.date <= DATE(:reportDate) + INTERVAL '1 day'
                AND rn.cancelled = false

            ORDER BY le.date ASC
            """, nativeQuery = true)
    List<DailyReceiptDetailDTO> getDailyReceiptDetails(@Param("reportDate") LocalDate reportDate);

    // Native query for summing the amount
    @Query(value = """
            SELECT COALESCE(SUM(amount), 0) FROM (
                SELECT d.amount AS amount FROM discount d
                WHERE d.date >= :startDate AND d.date <= DATE(:endDate) + INTERVAL '1 day'
                UNION ALL
                SELECT -d.amount AS amount FROM discount d
                WHERE d.cancelled_at >= :startDate AND d.cancelled_at < DATE(:endDate) + INTERVAL '1 day'
            ) activity
            """, nativeQuery = true)
    BigDecimal getDiscountSumAmountByDateBetween(@Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

}

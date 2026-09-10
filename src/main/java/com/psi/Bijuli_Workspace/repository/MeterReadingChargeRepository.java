package com.psi.Bijuli_Workspace.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.dto.additional_report.MeterRankingFlatDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;

@Repository
public interface MeterReadingChargeRepository extends JpaRepository<MeterReadingCharge, Long> {
    Optional<MeterReadingCharge> findTopByCustomerIdOrderByYearDescMonthDesc(Long customerId);

    Optional<MeterReadingCharge> findByInvoiceNumber(String invoiceNumber);

    MeterReadingCharge findTopByCustomerAndCancelledFalseOrderByIdDesc(Customer customer);

    // Find the most recent uncancelled charges for a set of customer IDs
    @Query("SELECT m FROM MeterReadingCharge m WHERE m.customer.id IN :customerIds AND m.cancelled = false " +
            "AND m.id = (SELECT MAX(m2.id) FROM MeterReadingCharge m2 WHERE m2.customer.id = m.customer.id AND m2.cancelled = false)")
    List<MeterReadingCharge> findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(Set<Long> customerIds);

    @Query("SELECT c.customer.id, c FROM MeterReadingCharge c WHERE c.id IN (" +
            "SELECT MAX(c2.id) FROM MeterReadingCharge c2 WHERE c2.customer.id IN :customerIds GROUP BY c2.customer.id)")
    List<Object[]> findLastChargesForCustomers(@Param("customerIds") Set<Long> customerIds);

    boolean existsByCustomerAndYearGreaterThanAndCancelledFalse(Customer customer, int year);

    Optional<MeterReadingCharge> findTopByCustomerAndYearAndMonthAndCancelledFalse(
            Customer customer, int year, int month);

    @Query(value = "SELECT * FROM charge c " +
            "JOIN meter_reading_charge mrc ON c.id = mrc.id " +
            "WHERE c.customer_id = :customerId " +
            "AND mrc.year = :year " +
            "ORDER BY mrc.upload_date DESC " +
            "LIMIT 12", nativeQuery = true)
    List<MeterReadingCharge> getMeterReadingOfTheYear(@Param("customerId") Long customerId,
            @Param("year") int year);

    @Query(value = """
            SELECT
                c.id,
                c.customer_id,
                c.amount,
                c.paid,
                c.paid_date,
                c.cancelled,
                c.cancelled_date,
                c.created_date,
                c.penalty_applicable,
                c.charge_type,

                mrc.year,
                mrc.month,
                mrc.reading,
                mrc.consumption_units,
                mrc.upload_date,
                mrc.verified_date,
                mrc.invoice_number
            FROM charge c
            JOIN meter_reading_charge mrc ON c.id = mrc.id
            WHERE c.customer_id = :customerId
              AND c.cancelled = false
              AND c.charge_type = 'M'
            ORDER BY mrc.upload_date DESC
            """, nativeQuery = true)
    Page<MeterReadingCharge> getMeterReadingsForCustomer(@Param("customerId") Long customerId, Pageable pageable);

    @Query(value = """
            WITH latest_readings AS (
                SELECT
                    ch.customer_id,
                    mrc.year,
                    mrc.month,
                    mrc.reading,
                    mrc.upload_date,
                    ch.cancelled
                FROM meter_reading_charge mrc
                INNER JOIN charge ch ON mrc.id = ch.id
                WHERE mrc.upload_date = (
                    SELECT MAX(mrc2.upload_date)
                    FROM meter_reading_charge mrc2
                    INNER JOIN charge ch2 ON mrc2.id = ch2.id
                    WHERE ch2.customer_id = ch.customer_id
                    AND ch2.cancelled = false
                )
            )
            SELECT DISTINCT
                c.id AS customerId,
                COALESCE((
                    SELECT lr.reading
                    FROM latest_readings lr
                    WHERE lr.customer_id = c.id
                ), 0) AS previousReading
            FROM customer c
            WHERE c.active = true
            AND EXISTS (
                SELECT 1
                FROM latest_readings lr
                WHERE lr.customer_id = c.id
                AND (
                    NOT (lr.year = :year AND lr.month = :month)
                )
            )
            """, nativeQuery = true)
    List<Object[]> findCustomersWithoutReadingForMonth(@Param("year") int year, @Param("month") int month);

    @Query("""
                SELECT new com.psi.Bijuli_Workspace.dto.additional_report.MeterRankingFlatDTO(
                    c.customersNameEnglish,
                    c.customerNo,
                    ct.customerTypeName,
                    ar.ampereRating,
                    c.meterSerial,
                    mrc.consumptionUnits,
                    COALESCE(t.transformerName, 'UNASSIGNED')
                )
                FROM MeterReadingCharge mrc
                JOIN mrc.customer c
                JOIN c.customerType ct
                JOIN c.ampereRating ar
                LEFT JOIN c.transformer t
                WHERE mrc.year = :year
                  AND mrc.month = :month
                  AND mrc.cancelled = false
                  AND mrc.uploadDate = (
                        SELECT MAX(m2.uploadDate)
                        FROM MeterReadingCharge m2
                        WHERE m2.customer = mrc.customer
                          AND m2.year = :year
                          AND m2.month = :month
                          AND m2.cancelled = false
                  )
                ORDER BY
                    COALESCE(t.transformerName, 'UNASSIGNED'),
                    ct.customerTypeName,
                    ar.ampereRating,
                    mrc.consumptionUnits DESC
            """)
    List<MeterRankingFlatDTO> fetchRankingData(
            @Param("year") int year,
            @Param("month") int month);

    @Query("""
                SELECT mrc.month, COALESCE(SUM(mrc.consumptionUnits), 0)
                FROM MeterReadingCharge mrc
                WHERE (
                    (mrc.year = :startYear AND mrc.month >= 4) OR
                    (mrc.year = :endYear AND mrc.month <= 3)
                )
                  AND mrc.cancelled = false
                GROUP BY mrc.year, mrc.month
                ORDER BY mrc.year, mrc.month
            """)
    List<Object[]> getMonthlyUnitConsumptionForFiscalYear(
            @Param("startYear") int startYear,
            @Param("endYear") int endYear);

}
package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;

@Repository
public interface VatRepository extends JpaRepository<Vat, Long> {

    Optional<Vat> findByCharge(MeterReadingCharge charge);

    Optional<Vat> findByChargeId(Long chargeId);

    @Query("""
            SELECT v
            FROM Vat v
            JOIN FETCH v.charge charge
            JOIN FETCH charge.customer customer
            WHERE charge.invoiceCancelled = false
              AND charge.invoiceNumber IS NOT NULL
              AND TRIM(charge.invoiceNumber) <> ''
              AND charge.uploadDate >= :startDateTime
              AND charge.uploadDate < :endDateTime
            ORDER BY charge.uploadDate ASC, charge.invoiceNumber ASC
            """)
    List<Vat> findIssuedInvoiceVats(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime);

    @Query("SELECT v FROM Vat v WHERE v.charge.id IN :chargeIds")
    List<Vat> findByChargeIds(@Param("chargeIds") List<Long> chargeIds);

    @Query("SELECT v.charge.id, v.vatAmount FROM Vat v WHERE v.charge.id IN :chargeIds")
    List<Object[]> findVatAmountsByChargeIds(@Param("chargeIds") List<Long> chargeIds);
}

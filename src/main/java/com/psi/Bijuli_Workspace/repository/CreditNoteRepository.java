package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.CreditNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CreditNoteRepository extends JpaRepository<CreditNote, Long> {
    Optional<CreditNote> findByCreditNoteNumber(String creditNoteNumber);
    List<CreditNote> findAllByOrderByCreatedAtDesc();
    Optional<CreditNote> findFirstByOriginalInvoiceIdOrderByCreatedAtDesc(Long invoiceId);

    @Query("""
            SELECT c FROM CreditNote c
            JOIN FETCH c.originalInvoice invoice
            JOIN FETCH invoice.customer customer
            WHERE invoice.year = :year AND invoice.month = :month
            ORDER BY c.creditNoteDate ASC, c.id ASC
            """)
    List<CreditNote> findByOriginalInvoicePeriod(@Param("year") int year, @Param("month") int month);

    @Query("""
            SELECT c FROM CreditNote c
            WHERE c.originalInvoice.invoiceNumber = COALESCE(:invoiceNumber, c.originalInvoice.invoiceNumber)
            AND c.creditNoteDate >= COALESCE(:startDate, c.creditNoteDate)
            AND c.creditNoteDate <= COALESCE(:endDate, c.creditNoteDate)
            ORDER BY c.createdAt DESC
            """)
    Page<CreditNote> search(@Param("invoiceNumber") String invoiceNumber,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
    boolean existsByOriginalInvoiceId(Long invoiceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CreditNote c JOIN FETCH c.originalInvoice WHERE c.creditNoteNumber = :number")
    Optional<CreditNote> findByNumberForUpdate(@Param("number") String number);
}

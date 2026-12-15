package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.Discount;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Discount d WHERE d.id = :id")
    Optional<Discount> findByIdForUpdate(@Param("id") Long id);

    Discount findByReversalLedgerEntryId(Long reversalLedgerEntryId);
    // Native query for retrieving Discount entities
    @Query(value = "SELECT * FROM discount d " +
            "WHERE d.date >= :startDate AND d.date <= DATE(:endDate) + INTERVAL '1 day'", nativeQuery = true)
    List<Discount> findByDateBetween(@Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Native query for summing the amount
    @Query(value = "SELECT COALESCE(SUM(d.amount), 0) FROM discount d " +
            "WHERE d.date >= :startDate AND d.date <= DATE(:endDate) + INTERVAL '1 day'", nativeQuery = true)
    BigDecimal sumAmountByDateBetween(@Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    Discount findByLedgerEntryId(Long ledgerEntryId);

    List<Discount> findByLedgerEntry_Customer_IdOrderByDateDesc(Long customerId);
}

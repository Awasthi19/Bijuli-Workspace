package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.Discount;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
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
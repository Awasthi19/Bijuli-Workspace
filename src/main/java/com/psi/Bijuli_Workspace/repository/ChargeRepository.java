// ChargeRepository.java
package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

import com.psi.Bijuli_Workspace.model.Charge;

@Repository
public interface ChargeRepository extends JpaRepository<Charge, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Charge c WHERE c.id = :id")
    java.util.Optional<Charge> findByIdForUpdate(@Param("id") Long id);

    List<Charge> findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(Long customerId);

    List<Charge> findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateBetweenOrderByIdAsc(
            Long customerId, LocalDateTime startDate, LocalDateTime endDate);

    List<Charge> findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateGreaterThanEqualOrderByIdAsc(
            Long customerId, LocalDateTime startDate);

    List<Charge> findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateLessThanEqualOrderByIdAsc(
            Long customerId, LocalDateTime endDate);

    @Query("SELECT c FROM Charge c LEFT JOIN FETCH c.customer customer "
            + "LEFT JOIN FETCH customer.customerType WHERE c.paid = false "
            + "AND c.cancelled = false AND c.penaltyApplicable = true ORDER BY c.id ASC")
    List<Charge> findUnpaidPenaltyApplicableCharges();

    /**
     * Batch fetch unpaid charges for multiple customers
     * Use JOIN FETCH to avoid lazy loading issues
     */
    @Query("SELECT c FROM Charge c " +
            "LEFT JOIN FETCH c.customer " +
            "WHERE c.customer.id IN :customerIds " +
            "AND c.paid = false " +
            "AND c.cancelled = false " +
            "ORDER BY c.id ASC")
    List<Charge> findByCustomerIdInAndPaidFalseAndCancelledFalse(
            @Param("customerIds") List<Long> customerIds);

    @Query("""
                SELECT CASE WHEN COUNT(ac) > 0 THEN true ELSE false END
                FROM AdministrativeCharge ac
                WHERE ac.customer.id = :customerId
                AND ac.description = :description
            """)
    boolean existsAdministrativeChargeForCustomerAndDescription(
            @Param("customerId") Long customerId,
            @Param("description") String description);

    @Query("""
                SELECT c.dedupKey
                FROM AdministrativeCharge c
                WHERE c.dedupKey IN :keys
            """)
    List<String> findExistingDedupKeys(@Param("keys") List<String> keys);

}

package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.AuditTrail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {
    @Query("SELECT DISTINCT a.action FROM AuditTrail a "
            + "WHERE a.action IS NOT NULL AND a.action <> '' ORDER BY a.action")
    List<String> findDistinctActions();

    @Query("SELECT DISTINCT a.entityType FROM AuditTrail a "
            + "WHERE a.entityType IS NOT NULL AND a.entityType <> '' ORDER BY a.entityType")
    List<String> findDistinctEntityTypes();

    @Query("SELECT DISTINCT a.userId FROM AuditTrail a "
            + "WHERE a.userId IS NOT NULL AND a.userId <> '' ORDER BY a.userId")
    List<String> findDistinctUserIds();

    @Query("SELECT DISTINCT a.invoiceNumber FROM AuditTrail a "
            + "WHERE a.invoiceNumber IS NOT NULL AND a.invoiceNumber <> '' ORDER BY a.invoiceNumber")
    List<String> findDistinctInvoiceNumbers();

    @Query("SELECT DISTINCT a.success FROM AuditTrail a ORDER BY a.success")
    List<Boolean> findDistinctSuccessValues();

    @Query("""
            SELECT a FROM AuditTrail a
            WHERE a.timestamp >= COALESCE(:from, a.timestamp)
              AND a.timestamp < COALESCE(:to, a.timestamp + 1 day)
              AND (COALESCE(:userId, '') = '' OR a.userId = :userId)
              AND (COALESCE(:action, '') = '' OR a.action = :action)
              AND (COALESCE(:entityType, '') = '' OR a.entityType = :entityType)
              AND a.success = COALESCE(:success, a.success)
              AND (COALESCE(:invoiceNumber, '') = '' OR a.invoiceNumber = :invoiceNumber)
            ORDER BY a.timestamp DESC, a.id DESC
            """)
    Page<AuditTrail> search(@Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("userId") String userId,
            @Param("action") String action,
            @Param("entityType") String entityType,
            @Param("success") Boolean success,
            @Param("invoiceNumber") String invoiceNumber,
            Pageable pageable);
}

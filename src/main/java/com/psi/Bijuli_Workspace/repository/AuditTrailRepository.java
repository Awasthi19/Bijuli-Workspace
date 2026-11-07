package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.AuditTrail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, Long> {
    @Query("SELECT DISTINCT a.action FROM AuditTrail a ORDER BY a.action")
    List<String> findDistinctActions();

    @Query("SELECT DISTINCT a.userId FROM AuditTrail a "
            + "WHERE a.userId IS NOT NULL AND a.userId <> '' ORDER BY a.userId")
    List<String> findDistinctUserIds();

    @Query("""
            SELECT a FROM AuditTrail a
            WHERE a.dateBs >= COALESCE(:fromBs, a.dateBs)
              AND a.dateBs <= COALESCE(:toBs, a.dateBs)
              AND (COALESCE(:userId, '') = '' OR a.userId = :userId)
              AND (COALESCE(:action, '') = '' OR a.action = :action)
              AND (
                  COALESCE(:search, '') = ''
                  OR LOWER(COALESCE(a.documentNumber, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(COALESCE(a.customerName, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(COALESCE(a.customerNo, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(COALESCE(a.customerPan, '')) LIKE LOWER(CONCAT('%', :search, '%'))
              )
            ORDER BY a.dateBs DESC, a.id DESC
            """)
    Page<AuditTrail> search(@Param("fromBs") String fromBs,
            @Param("toBs") String toBs,
            @Param("userId") String userId,
            @Param("action") String action,
            @Param("search") String search,
            Pageable pageable);
}

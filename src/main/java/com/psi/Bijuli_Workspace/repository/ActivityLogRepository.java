package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    @Query("SELECT a FROM ActivityLog a WHERE " +
           "LOWER(a.action) LIKE LOWER(CONCAT('%', :filter, '%')) OR " +
           "LOWER(a.username) LIKE LOWER(CONCAT('%', :filter, '%')) OR " +
           "CAST(a.customerNo AS string) LIKE CONCAT('%', :filter, '%') OR " +
           "LOWER(a.value) LIKE LOWER(CONCAT('%', :filter, '%')) OR " +
           "LOWER(CAST(a.timestamp AS string)) LIKE LOWER(CONCAT('%', :filter, '%'))")
    Page<ActivityLog> findByFilter(@Param("filter") String filter, Pageable pageable);
}
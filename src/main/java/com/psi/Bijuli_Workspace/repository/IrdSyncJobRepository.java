package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.IrdSyncJob;

import jakarta.persistence.LockModeType;

@Repository
public interface IrdSyncJobRepository extends JpaRepository<IrdSyncJob, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<IrdSyncJob> findFirstByStatusAndExpiresAtAfterOrderByCreatedAtAsc(String status, LocalDateTime now);

    @Query("SELECT j FROM IrdSyncJob j WHERE j.periodYear = :year "
            + "AND j.periodMonth = :month AND j.status IN :statuses "
            + "ORDER BY j.createdAt DESC")
    Optional<IrdSyncJob> findActiveForPeriod(@Param("year") int year, @Param("month") int month,
            @Param("statuses") Collection<String> statuses);

    @Modifying
    @Query("DELETE FROM IrdSyncJob j WHERE j.expiresAt <= :now AND j.status <> 'RUNNING'")
    int deleteExpired(@Param("now") LocalDateTime now);
}

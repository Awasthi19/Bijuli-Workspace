package com.psi.Bijuli_Workspace.documentation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.documentation.DocumentRecord.DocumentStatus;

@Repository
public interface DocumentRecordRepository extends JpaRepository<DocumentRecord, Long> {

       @Query("SELECT d FROM DocumentRecord d WHERE " +
                     "(:status IS NULL OR d.status = :status) AND " +
                     "(:templateId IS NULL OR d.template.id = :templateId) AND " +
                     "(:search IS NULL OR " +
                     " LOWER(d.title) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))" +
                     ") " +
                     "ORDER BY d.createdAt DESC")
       Page<DocumentRecord> search(
                     @Param("status") DocumentStatus status,
                     @Param("templateId") Long templateId,
                     @Param("search") String search,
                     Pageable pageable);
}

package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.ReceiptNumber;

@Repository
public interface ReceiptNumberRepository extends JpaRepository<ReceiptNumber, Long> {
    @Query("SELECT r.name FROM ReceiptNumber r WHERE r.name LIKE :prefix || '%' ORDER BY r.id DESC LIMIT 1")
    String getLatestReceiptByPrefix(@Param("prefix") String prefix);

    @Query("SELECT r FROM ReceiptNumber r WHERE r.name = :name")
    ReceiptNumber findByName(@Param("name") String name);
}
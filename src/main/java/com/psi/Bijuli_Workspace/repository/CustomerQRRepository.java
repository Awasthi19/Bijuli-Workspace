package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.CustomerQR;

public interface CustomerQRRepository extends JpaRepository<CustomerQR, Long> {
    Optional<CustomerQR> findByCustomerIdAndCreatedDate(Long customerId, LocalDate createdDate);
    Optional<CustomerQR> findByValidationTraceId(String validationTraceId);
    List<CustomerQR> findAllByStatus(String status);
}

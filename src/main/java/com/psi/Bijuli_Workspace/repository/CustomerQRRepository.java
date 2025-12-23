package com.psi.Bijuli_Workspace.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.CustomerQR;

public interface CustomerQRRepository extends JpaRepository<CustomerQR, Long> {
    Optional<CustomerQR> findByCustomerIdAndCreatedDate(Long customerId, LocalDate createdDate);
    Optional<CustomerQR> findByValidationTraceId(String validationTraceId);
    Optional<CustomerQR> findByValidationTraceIdAndStatus(String validationTraceId, CustomerQR.QRStatus status);
    List<CustomerQR> findByCustomerIdAndStatus(Long customerId, CustomerQR.QRStatus status);
    List<CustomerQR> findAllByStatus(CustomerQR.QRStatus status);
    void deleteAllByStatus(CustomerQR.QRStatus status);
}

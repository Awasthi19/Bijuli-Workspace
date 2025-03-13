package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.ChargePayment;

public interface ChargePaymentRepository extends JpaRepository<ChargePayment, Long> {
    List<ChargePayment> findByReceiptNumber(String receiptNumber);
}
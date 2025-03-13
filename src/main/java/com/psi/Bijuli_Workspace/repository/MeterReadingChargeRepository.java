package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;

public interface MeterReadingChargeRepository extends JpaRepository<MeterReadingCharge, Long> {
    Optional<MeterReadingCharge> findTopByCustomerIdOrderByYearDescMonthDesc(Long customerId);
    MeterReadingCharge findTopByCustomerOrderByIdDesc(Customer customer);
}

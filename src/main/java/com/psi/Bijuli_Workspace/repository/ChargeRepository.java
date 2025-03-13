// ChargeRepository.java
package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.psi.Bijuli_Workspace.model.Charge;

public interface ChargeRepository extends JpaRepository<Charge, Long> {
    List<Charge> findByCustomerIdAndPaidFalseOrderByIdAsc(Long customerId);
}

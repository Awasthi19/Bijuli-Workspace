// ChargeRepository.java
package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.Charge;

@Repository
public interface ChargeRepository extends JpaRepository<Charge, Long> {
    List<Charge> findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(Long customerId);
}

package com.psi.Bijuli_Workspace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.VatRule;

@Repository
public interface VatRuleRepository extends JpaRepository<VatRule, Long> {

    List<VatRule> findByCustomerTypeAndActiveTrueOrderByMinThresholdAsc(CustomerType customerType);

    List<VatRule> findByCustomerTypeIsNullAndActiveTrueOrderByMinThresholdAsc();

    List<VatRule> findByActiveTrue();
}

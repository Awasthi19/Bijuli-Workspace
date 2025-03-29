package com.psi.Bijuli_Workspace.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.CustomerType;

@Repository
public interface CustomerTypeRepository extends JpaRepository<CustomerType, Long> {
    // Find CustomerType by both name and ampere rating
    Optional<CustomerType> findByCustomerTypeNameAndAmpereRating(String customerTypeName, String ampereRating);
}

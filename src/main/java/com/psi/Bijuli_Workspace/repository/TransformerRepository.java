package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.Transformer;

@Repository
public interface TransformerRepository extends JpaRepository<Transformer, Long> {

    // Optional: find by transformer name
    Transformer findByTransformerName(String transformerName);
}

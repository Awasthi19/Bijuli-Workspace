package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.BranchOfficial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BranchOfficialRepository extends JpaRepository<BranchOfficial, Long> {
    List<BranchOfficial> findByNameContaining(String name);
}
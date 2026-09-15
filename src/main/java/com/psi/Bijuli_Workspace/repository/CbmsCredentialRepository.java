package com.psi.Bijuli_Workspace.repository;

import com.psi.Bijuli_Workspace.model.CbmsCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CbmsCredentialRepository extends JpaRepository<CbmsCredential, Long> {
    Optional<CbmsCredential> findFirstByActiveTrueOrderByUpdatedAtDesc();
    List<CbmsCredential> findAllByOrderByUpdatedAtDesc();
}

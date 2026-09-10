package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.Zone;

@Repository
public interface ZoneRepository extends JpaRepository<Zone, Long> {

    Zone findByZoneName(String zoneName);
}

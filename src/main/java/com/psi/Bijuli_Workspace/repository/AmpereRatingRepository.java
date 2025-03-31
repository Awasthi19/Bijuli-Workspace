package com.psi.Bijuli_Workspace.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.psi.Bijuli_Workspace.model.AmpereRating;

@Repository
public interface AmpereRatingRepository extends JpaRepository<AmpereRating, Long> {
    // Find by AmpereRating Id
    AmpereRating findById(long id);
    
}

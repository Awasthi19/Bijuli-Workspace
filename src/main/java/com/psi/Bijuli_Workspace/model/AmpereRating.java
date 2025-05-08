package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ampere_rating")
public class AmpereRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ampereRating;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAmpereRating() { return ampereRating; }
    public void setAmpereRating(String ampereRating) { this.ampereRating = ampereRating;   }

    // constructor
    public AmpereRating() { }
    public AmpereRating(Long id, String ampereRating) {
        this.id = id;
        this.ampereRating = ampereRating;
    }
    
    
}
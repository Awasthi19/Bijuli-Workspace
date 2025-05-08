package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("A")
public class AdministrativeCharge extends Charge {
    // No additional fields required
    @Column(nullable = false)
    private String description;

    // Getters and Setters
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
}
package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMINISTRATIVE")
public class AdministrativeCharge extends Charge {
    // No additional fields required
}
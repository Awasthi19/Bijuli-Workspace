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

    /**
     * Deduplication key.
     * 
     * - NULL allowed (for legacy / non-dedup records)
     * - Uniqueness enforced at DB level for non-null values
     */
    @Column(name = "dedup_key", length = 255)
    private String dedupKey;

    // Constructor - set penalty applicable if needed
    public AdministrativeCharge() {
        super();
        this.setPenaltyApplicable(true); // Set to true if admin charges have penalties
    }

    // Getters and Setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDedupKey() {
        return dedupKey;
    }
    public void setDedupKey(String dedupKey) {
        this.dedupKey = dedupKey;
    }

}
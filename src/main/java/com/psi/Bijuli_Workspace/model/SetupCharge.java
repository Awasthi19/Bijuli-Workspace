package com.psi.Bijuli_Workspace.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "setup_charge")
public class SetupCharge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    /**
     * System-defined setup charge groups are seeded for every tenant and must
     * remain available because application workflows look them up by name.
     */
    @Column(name = "system_defined", nullable = false)
    private boolean systemDefined;

    @OneToMany(mappedBy = "setupCharge", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SetupSubcharge> charges;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isSystemDefined() {
        return systemDefined;
    }

    public void setSystemDefined(boolean systemDefined) {
        this.systemDefined = systemDefined;
    }

    public List<SetupSubcharge> getCharges() {
        return charges;
    }

    public void setCharges(List<SetupSubcharge> charges) {
        this.charges = charges;
    }

}

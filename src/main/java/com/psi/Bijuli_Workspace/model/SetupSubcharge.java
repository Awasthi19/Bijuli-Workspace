package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "setup_subcharge")
public class SetupSubcharge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name; 
    private BigDecimal amount; 

    @ManyToOne
    @JoinColumn(name = "customer_type")
    private CustomerType customerType;

    @ManyToOne
    @JoinColumn(name = "ampere_rating_id")
    private AmpereRating ampereRating;

    @ManyToOne
    @JoinColumn(name = "setup_charge_id") 
    private SetupCharge setupCharge;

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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }

    public SetupCharge getSetupCharge() {
        return setupCharge;
    }

    public void setSetupCharge(SetupCharge setupCharge) {
        this.setupCharge = setupCharge;
    }

    public AmpereRating getAmpereRating() {
        return ampereRating;
    }

    public void setAmpereRating(AmpereRating ampereRating) {
        this.ampereRating = ampereRating;
    }
    
}

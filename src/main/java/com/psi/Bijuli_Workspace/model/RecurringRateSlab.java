package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;


@Entity
@Table(
    name = "recurring_rate_slab",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {
            "recurring_rate_id",
            "ampere_rating_id",
            "customer_type_id"
        }
    )
)
public class RecurringRateSlab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "recurring_rate_id", nullable = false)
    private RecurringRates recurringRate;

    @ManyToOne
    @JoinColumn(name = "ampere_rating_id", nullable = false)
    private AmpereRating ampereRating;

    @ManyToOne
    @JoinColumn(name = "customer_type_id", nullable = false)
    private CustomerType customerType;

    @Column(nullable = false)
    private BigDecimal amount;

    // Getters and Setters  
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public RecurringRates getRecurringRate() {
        return recurringRate;
    }
    public void setRecurringRate(RecurringRates recurringRate) {
        this.recurringRate = recurringRate;
    }
    public AmpereRating getAmpereRating() {
        return ampereRating;
    }
    public void setAmpereRating(AmpereRating ampereRating) {
        this.ampereRating = ampereRating;
    }
    public CustomerType getCustomerType() {
        return customerType;
    }
    public void setCustomerType(CustomerType customerType) {
        this.customerType = customerType;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
}

package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "charge")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "charge_type", discriminatorType = DiscriminatorType.CHAR, length = 1)
@DiscriminatorValue("C")
public abstract class Charge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private boolean paid = false;

    @Column(name = "paid_date")
    private LocalDateTime paidDate;

    @OneToMany(mappedBy = "charge", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ChargePayment> payments = new ArrayList<>();

    @Column(nullable = false)
    private boolean cancelled = false;

    @Column(name = "cancelled_date")
    private LocalDateTime cancelledDate;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(nullable = false)
    private boolean penaltyApplicable = false;

    public boolean isPenaltyApplicable() {
        return penaltyApplicable;
    }

    public void setPenaltyApplicable(boolean penaltyApplicable) {
        this.penaltyApplicable = penaltyApplicable;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDateTime getPaidDate() {
        return paidDate;
    }

    public void setPaidDate(LocalDateTime paidDate) {
        this.paidDate = paidDate;
    }

    public List<ChargePayment> getPayments() {
        return payments;
    }

    // Helper Methods
    public void addPayment(ChargePayment payment) {
        payments.add(payment);
        payment.setCharge(this);
    }

    // public BigDecimal getTotalPaid() {
    //     return payments.stream()
    //             .filter(p -> !p.isCancelled()) // Exclude cancelled payments
    //             .map(ChargePayment::getAmount)
    //             .reduce(BigDecimal.ZERO, BigDecimal::add);
    // }

    // public boolean isFullyPaid() {
    //     BigDecimal totalValidPayments = payments.stream()
    //             .filter(p -> !p.isCancelled()) // Exclude cancelled payments
    //             .map(ChargePayment::getAmount)
    //             .reduce(BigDecimal.ZERO, BigDecimal::add);

    //     return totalValidPayments.compareTo(amount) >= 0;
    // }

    public Boolean getCancelled() {
        return cancelled;
    }

    public void setCancelled(Boolean cancelled) {
        this.cancelled = cancelled;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public LocalDateTime getCancelledDate() {
        return cancelledDate;
    }

    public void setCancelledDate(LocalDateTime cancelledDate) {
        this.cancelledDate = cancelledDate;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdDate == null) {
            this.createdDate = LocalDateTime.now();
        }
    }

}

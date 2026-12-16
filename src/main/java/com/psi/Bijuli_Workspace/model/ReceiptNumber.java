package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "receipt_number")
public class ReceiptNumber {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @Column(nullable = false)
    private boolean cancelled = false;

    @Column(name = "cancelled_date")
    private LocalDateTime cancelledDate;

    // Receipt display snapshot; ledger balances remain the source for accounting.
    @Column(name = "balance_after_payment_snapshot", precision = 19, scale = 2)
    private BigDecimal balanceAfterPaymentSnapshot;

    // Constructor
    public ReceiptNumber() {
        // Default constructor
    }

    public ReceiptNumber(String name) {
        this.name = name;
    }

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

    public BigDecimal getBalanceAfterPaymentSnapshot() {
        return balanceAfterPaymentSnapshot;
    }

    public void setBalanceAfterPaymentSnapshot(BigDecimal balanceAfterPaymentSnapshot) {
        this.balanceAfterPaymentSnapshot = balanceAfterPaymentSnapshot;
    }

    public BigDecimal getReceiptBalance(BigDecimal ledgerBalance) {
        return balanceAfterPaymentSnapshot == null ? ledgerBalance : balanceAfterPaymentSnapshot;
    }

}

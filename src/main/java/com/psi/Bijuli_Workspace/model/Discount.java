package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "discount")
public class Discount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime date;

    private String reason; 

    @OneToOne
    @JoinColumn(name = "ledger_entry_id", nullable = false, unique = true)
    private LedgerEntry ledgerEntry; // Foreign key to LedgerEntry

    @Column(name = "allocation_tracking", nullable = false)
    private boolean allocationTracking;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_by")
    private String cancelledBy;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @OneToOne
    @JoinColumn(name = "reversal_ledger_entry_id", unique = true)
    private LedgerEntry reversalLedgerEntry;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LedgerEntry getLedgerEntry() { return ledgerEntry; }
    public void setLedgerEntry(LedgerEntry ledgerEntry) { this.ledgerEntry = ledgerEntry; }
    public boolean isAllocationTracking() { return allocationTracking; }
    public void setAllocationTracking(boolean allocationTracking) { this.allocationTracking = allocationTracking; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public String getCancelledBy() { return cancelledBy; }
    public void setCancelledBy(String cancelledBy) { this.cancelledBy = cancelledBy; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public LedgerEntry getReversalLedgerEntry() { return reversalLedgerEntry; }
    public void setReversalLedgerEntry(LedgerEntry reversalLedgerEntry) { this.reversalLedgerEntry = reversalLedgerEntry; }
}

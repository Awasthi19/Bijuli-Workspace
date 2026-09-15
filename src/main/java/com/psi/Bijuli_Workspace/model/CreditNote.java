package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "credit_notes")
public class CreditNote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "credit_note_number", nullable = false, unique = true, length = 60)
    private String creditNoteNumber;
    @ManyToOne(optional = false)
    @JoinColumn(name = "original_invoice_id", nullable = false)
    private MeterReadingCharge originalInvoice;
    @Column(name = "credit_note_date", nullable = false)
    private LocalDate creditNoteDate;
    @Column(nullable = false, length = 1000)
    private String reason;
    @Column(name = "customer_name", length = 255)
    private String customerName;
    @Column(name = "taxable_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal taxableAmount;
    @Column(name = "vat_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal vatAmount;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "created_by", nullable = false, length = 150)
    private String createdBy;
    @Column(name = "is_synced", nullable = false)
    private boolean synced;
    @Column(name = "is_exported", nullable = false)
    private boolean exported;
    @Column(name = "exported_date")
    private LocalDateTime exportedDate;
    @Column(name = "last_sync_attempt")
    private LocalDateTime lastSyncAttempt;
    @Column(name = "cbms_response_code", length = 32)
    private String cbmsResponseCode;
    @Column(name = "cbms_message", length = 2000)
    private String cbmsMessage;
    @Column(name = "cbms_last_error", length = 2000)
    private String cbmsLastError;

    @jakarta.persistence.PrePersist
    void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public String getCreditNoteNumber() { return creditNoteNumber; }
    public void setCreditNoteNumber(String value) { creditNoteNumber = value; }
    public MeterReadingCharge getOriginalInvoice() { return originalInvoice; }
    public void setOriginalInvoice(MeterReadingCharge value) { originalInvoice = value; }
    public LocalDate getCreditNoteDate() { return creditNoteDate; }
    public void setCreditNoteDate(LocalDate value) { creditNoteDate = value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason = value; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String value) { customerName = value; }
    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(BigDecimal value) { taxableAmount = value; }
    public BigDecimal getVatAmount() { return vatAmount; }
    public void setVatAmount(BigDecimal value) { vatAmount = value; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal value) { total = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String value) { createdBy = value; }
    public boolean isSynced() { return synced; }
    public void setSynced(boolean value) { synced = value; }
    public boolean isExported() { return exported; }
    public void setExported(boolean value) { exported = value; }
    public LocalDateTime getExportedDate() { return exportedDate; }
    public void setExportedDate(LocalDateTime value) { exportedDate = value; }
    public LocalDateTime getLastSyncAttempt() { return lastSyncAttempt; }
    public void setLastSyncAttempt(LocalDateTime value) { lastSyncAttempt = value; }
    public String getCbmsResponseCode() { return cbmsResponseCode; }
    public void setCbmsResponseCode(String value) { cbmsResponseCode = value; }
    public String getCbmsMessage() { return cbmsMessage; }
    public void setCbmsMessage(String value) { cbmsMessage = value; }
    public String getCbmsLastError() { return cbmsLastError; }
    public void setCbmsLastError(String value) { cbmsLastError = value; }
}

package com.psi.Bijuli_Workspace.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("M")
public class MeterReadingCharge extends Charge {

    @Column(nullable = false)
    private int year;

    @Column(nullable = false)
    private int month;

    @Column(name = "reading")
    private int Reading;

    @Column(name = "consumption_units")
    private int consumptionUnits;

    @Column(name = "upload_date")
    private LocalDateTime uploadDate;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    @Column(name = "invoice_number", length = 50)
    private String invoiceNumber;

    @Column(name = "invoice_cancelled", nullable = false)
    private boolean invoiceCancelled = false;

    @Column(name = "print_count", nullable = false)
    private int printCount = 0;

    @Column(name = "is_synced", nullable = false)
    private boolean synced = false;

    @Column(name = "is_exported", nullable = false)
    private boolean exported = false;

    @Column(name = "last_sync_attempt")
    private LocalDateTime lastSyncAttempt;

    @Column(name = "synced_date")
    private LocalDateTime syncedDate;

    @Column(name = "exported_date")
    private LocalDateTime exportedDate;

    @Column(name = "cbms_response_code", length = 32)
    private String cbmsResponseCode;

    @Column(name = "cbms_message", length = 2000)
    private String cbmsMessage;

    @Column(name = "cbms_last_error", length = 2000)
    private String cbmsLastError;

    // Constructor to set penalty applicable by default
    public MeterReadingCharge() {
        super();
        this.setPenaltyApplicable(true);
    }

    // Getters and Setters (unchanged)
    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getReading() {
        return Reading;
    }

    public void setReading(int Reading) {
        this.Reading = Reading;
    }

    public int getConsumptionUnits() {
        return consumptionUnits;
    }

    public void setConsumptionUnits(int consumptionUnits) {
        this.consumptionUnits = consumptionUnits;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }

    public LocalDateTime getVerifiedDate() {
        return verifiedDate;
    }

    public void setVerifiedDate(LocalDateTime verifiedDate) {
        this.verifiedDate = verifiedDate;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public boolean isInvoiceCancelled() { return invoiceCancelled; }
    public void setInvoiceCancelled(boolean invoiceCancelled) { this.invoiceCancelled = invoiceCancelled; }

    public int getPrintCount() { return printCount; }
    public void setPrintCount(int printCount) { this.printCount = printCount; }
    public boolean isSynced() { return synced; }
    public void setSynced(boolean synced) { this.synced = synced; }
    public boolean isExported() { return exported; }
    public void setExported(boolean exported) { this.exported = exported; }
    public LocalDateTime getLastSyncAttempt() { return lastSyncAttempt; }
    public void setLastSyncAttempt(LocalDateTime lastSyncAttempt) { this.lastSyncAttempt = lastSyncAttempt; }
    public LocalDateTime getSyncedDate() { return syncedDate; }
    public void setSyncedDate(LocalDateTime syncedDate) { this.syncedDate = syncedDate; }
    public LocalDateTime getExportedDate() { return exportedDate; }
    public void setExportedDate(LocalDateTime exportedDate) { this.exportedDate = exportedDate; }
    public String getCbmsResponseCode() { return cbmsResponseCode; }
    public void setCbmsResponseCode(String cbmsResponseCode) { this.cbmsResponseCode = cbmsResponseCode; }
    public String getCbmsMessage() { return cbmsMessage; }
    public void setCbmsMessage(String cbmsMessage) { this.cbmsMessage = cbmsMessage; }
    public String getCbmsLastError() { return cbmsLastError; }
    public void setCbmsLastError(String cbmsLastError) { this.cbmsLastError = cbmsLastError; }
}

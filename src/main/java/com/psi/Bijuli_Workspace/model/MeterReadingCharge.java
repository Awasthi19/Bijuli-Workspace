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
}
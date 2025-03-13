package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("METER_READING")
public class MeterReadingCharge extends Charge {
    
    @Column(nullable = false)
    private int year;
    
    @Column(nullable = false)
    private String month;
    
    @Column(name = "previous_reading")
    private BigDecimal previousReading;
    
    @Column(name = "current_reading")
    private BigDecimal currentReading;
    
    @Column(name = "consumption_units")
    private BigDecimal consumptionUnits;
    
    @Column(name = "upload_date")
    private LocalDateTime uploadDate;
    
    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;
    
    @Column(name = "meter_status")
    private String meterStatus;

    
    // Getters and Setters (unchanged)
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public BigDecimal getPreviousReading() { return previousReading; }
    public void setPreviousReading(BigDecimal previousReading) { this.previousReading = previousReading; }
    public BigDecimal getCurrentReading() { return currentReading; }
    public void setCurrentReading(BigDecimal currentReading) { this.currentReading = currentReading; }
    public BigDecimal getConsumptionUnits() { return consumptionUnits; }
    public void setConsumptionUnits(BigDecimal consumptionUnits) { this.consumptionUnits = consumptionUnits; }
    public LocalDateTime getUploadDate() { return uploadDate; }
    public void setUploadDate(LocalDateTime uploadDate) { this.uploadDate = uploadDate; }
    public LocalDateTime getVerifiedDate() { return verifiedDate; }
    public void setVerifiedDate(LocalDateTime verifiedDate) { this.verifiedDate = verifiedDate; }
    public String getMeterStatus() { return meterStatus; }
    public void setMeterStatus(String meterStatus) { this.meterStatus = meterStatus; }
}
package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@DiscriminatorValue("PENALTY")
public class PenaltyCharge extends Charge {

    @ManyToOne
    @JoinColumn(name = "meter_reading_charge_id", nullable = false)
    private MeterReadingCharge meterReadingCharge;

    @Column(name = "receipt_number")
    private String receiptNumber;

    // Getters and Setters
    public MeterReadingCharge getMeterReadingCharge() { return meterReadingCharge; }
    public void setMeterReadingCharge(MeterReadingCharge meterReadingCharge) { 
        this.meterReadingCharge = meterReadingCharge; 
    }

    public String getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }

}
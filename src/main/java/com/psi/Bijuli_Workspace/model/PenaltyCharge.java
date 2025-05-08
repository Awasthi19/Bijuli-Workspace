package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@DiscriminatorValue("P")
public class PenaltyCharge extends Charge {

    @ManyToOne
    @JoinColumn(name = "meter_reading_charge_id", nullable = false)
    private MeterReadingCharge meterReadingCharge;

    @ManyToOne
    @JoinColumn(name = "receipt_number_id")
    private ReceiptNumber receiptNumber;

    // Getters and Setters
    public MeterReadingCharge getMeterReadingCharge() { return meterReadingCharge; }
    public void setMeterReadingCharge(MeterReadingCharge meterReadingCharge) { 
        this.meterReadingCharge = meterReadingCharge; 
    }

    public ReceiptNumber getReceiptNumber() { return receiptNumber; }
    public void setReceiptNumber(ReceiptNumber receiptNumber) { this.receiptNumber = receiptNumber; }

}
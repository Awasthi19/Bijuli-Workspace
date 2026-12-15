package com.psi.Bijuli_Workspace.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
@DiscriminatorValue("P")
public class PenaltyCharge extends Charge {

    @ManyToOne
    @JoinColumn(name = "source_charge_id", nullable = false) // Changed column name
    private Charge sourceCharge; // Changed from MeterReadingCharge to Charge

    @ManyToOne
    @JoinColumn(name = "receipt_number_id")
    private ReceiptNumber receiptNumber;

    @ManyToOne
    @JoinColumn(name = "discount_id")
    private Discount discount;

    public PenaltyCharge() {
        super.setPenaltyApplicable(false); // Penalties themselves don't incur penalties
    }

    // Getters and Setters
    public Charge getSourceCharge() {
        return sourceCharge;
    }

    public void setSourceCharge(Charge sourceCharge) {
        this.sourceCharge = sourceCharge;
    }

    public ReceiptNumber getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(ReceiptNumber receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public Discount getDiscount() { return discount; }
    public void setDiscount(Discount discount) { this.discount = discount; }

}

package com.psi.Bijuli_Workspace.dto.reportdto;

public class ReceiptSummary {
    private String receiptRange;
    private String totalAmount;

    // getter and setter methods
    public ReceiptSummary(String range, String amount) {
        this.receiptRange = range;
        this.totalAmount = amount;
    }

    // Getters and Setters
    public String getRange() { return receiptRange; }
    public void setRange(String receiptRange) { this.receiptRange = receiptRange; }
    public String getTotalAmount() { return totalAmount; }
    public void setTotalAmount(String totalAmount) { this.totalAmount = totalAmount; }
}

package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class ChargePaymentDTO {
    private Long chargeId;
    private String chargeDescription;
    private BigDecimal amountPaid;
    private BigDecimal taxableAmount;
    private BigDecimal vatAmount;
    private BigDecimal vatExemptAmount;
    private BigDecimal vatPercent;

    // Getters and Setters
    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }
    public String getChargeDescription() { return chargeDescription; }
    public void setChargeDescription(String chargeDescription) { this.chargeDescription = chargeDescription; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(BigDecimal taxableAmount) { this.taxableAmount = taxableAmount; }
    public BigDecimal getVatAmount() { return vatAmount; }
    public void setVatAmount(BigDecimal vatAmount) { this.vatAmount = vatAmount; }
    public BigDecimal getVatExemptAmount() { return vatExemptAmount; }
    public void setVatExemptAmount(BigDecimal vatExemptAmount) { this.vatExemptAmount = vatExemptAmount; }
    public BigDecimal getVatPercent() { return vatPercent; }
    public void setVatPercent(BigDecimal vatPercent) { this.vatPercent = vatPercent; }
}

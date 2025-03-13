package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class ChargePaymentDTO {
    private Long chargeId;
    private String chargeDescription;
    private BigDecimal amountPaid;

    // Getters and Setters
    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }
    public String getChargeDescription() { return chargeDescription; }
    public void setChargeDescription(String chargeDescription) { this.chargeDescription = chargeDescription; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
}

package com.psi.Bijuli_Workspace.dto.posdto.v3;

import java.math.BigDecimal;

public class PosV3UnpaidChargeDTO {
    private Long chargeId;
    private String chargeType;
    private String description;
    private BigDecimal outstandingAmount;
    private String referenceDate;
    /** Values are {@code RECENT} and {@code NONRECENT}. */
    private String periodLabel;

    public Long getChargeId() { return chargeId; }
    public void setChargeId(Long chargeId) { this.chargeId = chargeId; }
    public String getChargeType() { return chargeType; }
    public void setChargeType(String chargeType) { this.chargeType = chargeType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getOutstandingAmount() { return outstandingAmount; }
    public void setOutstandingAmount(BigDecimal outstandingAmount) { this.outstandingAmount = outstandingAmount; }
    public String getReferenceDate() { return referenceDate; }
    public void setReferenceDate(String referenceDate) { this.referenceDate = referenceDate; }
    public String getPeriodLabel() { return periodLabel; }
    public void setPeriodLabel(String periodLabel) { this.periodLabel = periodLabel; }
}

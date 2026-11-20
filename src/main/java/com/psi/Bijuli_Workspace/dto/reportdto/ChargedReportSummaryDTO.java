package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class ChargedReportSummaryDTO {
    private BigDecimal previousDue = BigDecimal.ZERO;
    private BigDecimal tariffCharged = BigDecimal.ZERO;
    private BigDecimal penaltyCharged = BigDecimal.ZERO;
    private BigDecimal administrativeCharges = BigDecimal.ZERO;
    private BigDecimal totalReceivable = BigDecimal.ZERO;
    private BigDecimal collected = BigDecimal.ZERO;
    private BigDecimal closingDue = BigDecimal.ZERO;

    public BigDecimal getPreviousDue() { return previousDue; }
    public void setPreviousDue(BigDecimal previousDue) { this.previousDue = previousDue; }
    public BigDecimal getTariffCharged() { return tariffCharged; }
    public void setTariffCharged(BigDecimal tariffCharged) { this.tariffCharged = tariffCharged; }
    public BigDecimal getPenaltyCharged() { return penaltyCharged; }
    public void setPenaltyCharged(BigDecimal penaltyCharged) { this.penaltyCharged = penaltyCharged; }
    public BigDecimal getAdministrativeCharges() { return administrativeCharges; }
    public void setAdministrativeCharges(BigDecimal administrativeCharges) { this.administrativeCharges = administrativeCharges; }
    public BigDecimal getTotalReceivable() { return totalReceivable; }
    public void setTotalReceivable(BigDecimal totalReceivable) { this.totalReceivable = totalReceivable; }
    public BigDecimal getCollected() { return collected; }
    public void setCollected(BigDecimal collected) { this.collected = collected; }
    public BigDecimal getClosingDue() { return closingDue; }
    public void setClosingDue(BigDecimal closingDue) { this.closingDue = closingDue; }
}

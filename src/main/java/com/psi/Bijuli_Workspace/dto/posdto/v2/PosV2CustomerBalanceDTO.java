package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.math.BigDecimal;

public class PosV2CustomerBalanceDTO {
    private BigDecimal dueAmount;
    private BigDecimal advanceAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal totalAmount;

    public BigDecimal getDueAmount() { return dueAmount; }
    public void setDueAmount(BigDecimal dueAmount) { this.dueAmount = dueAmount; }

    public BigDecimal getAdvanceAmount() { return advanceAmount; }
    public void setAdvanceAmount(BigDecimal advanceAmount) { this.advanceAmount = advanceAmount; }

    public BigDecimal getPenaltyAmount() { return penaltyAmount; }
    public void setPenaltyAmount(BigDecimal penaltyAmount) { this.penaltyAmount = penaltyAmount; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
}

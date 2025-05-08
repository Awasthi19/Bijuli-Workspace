package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class BalanceSummary {
    private final BigDecimal advance; // Positive balance
    private final BigDecimal due;     // Negative balance (as positive amount owed)

    public BalanceSummary(BigDecimal positiveBalance, BigDecimal negativeBalance) {
        this.advance = negativeBalance.negate();
        this.due =  positiveBalance;// Convert negative to positive for "due"
    }

    public BigDecimal getAdvance() { return advance; }
    public BigDecimal getDue() { return due; }

}
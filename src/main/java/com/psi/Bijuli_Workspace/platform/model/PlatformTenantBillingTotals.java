package com.psi.Bijuli_Workspace.platform.model;

import java.math.BigDecimal;

public class PlatformTenantBillingTotals {
    private BigDecimal totalCharges = BigDecimal.ZERO;
    private BigDecimal totalPayments = BigDecimal.ZERO;
    private BigDecimal balance = BigDecimal.ZERO;

    public BigDecimal getTotalCharges() { return totalCharges; }
    public void setTotalCharges(BigDecimal totalCharges) { this.totalCharges = totalCharges; }
    public BigDecimal getTotalPayments() { return totalPayments; }
    public void setTotalPayments(BigDecimal totalPayments) { this.totalPayments = totalPayments; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}

package com.psi.Bijuli_Workspace.platform.dto;

import java.math.BigDecimal;

import com.psi.Bijuli_Workspace.platform.model.PlatformTenantBillingAlert;

public class PlatformTenantBillingSummaryResponse {
    private String tenantIdentifier;
    private BigDecimal totalCharges;
    private BigDecimal totalPayments;
    private BigDecimal balance;
    private BigDecimal dueAmount;
    private boolean due;
    private PlatformTenantBillingAlert alert;

    public String getTenantIdentifier() { return tenantIdentifier; }
    public void setTenantIdentifier(String tenantIdentifier) { this.tenantIdentifier = tenantIdentifier; }
    public BigDecimal getTotalCharges() { return totalCharges; }
    public void setTotalCharges(BigDecimal totalCharges) { this.totalCharges = totalCharges; }
    public BigDecimal getTotalPayments() { return totalPayments; }
    public void setTotalPayments(BigDecimal totalPayments) { this.totalPayments = totalPayments; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public BigDecimal getDueAmount() { return dueAmount; }
    public void setDueAmount(BigDecimal dueAmount) { this.dueAmount = dueAmount; }
    public boolean isDue() { return due; }
    public void setDue(boolean due) { this.due = due; }
    public PlatformTenantBillingAlert getAlert() { return alert; }
    public void setAlert(PlatformTenantBillingAlert alert) { this.alert = alert; }
}

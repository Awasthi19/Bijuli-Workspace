package com.psi.Bijuli_Workspace.dto;
import java.math.BigDecimal;

public class WalletPaymentRequest {
    private Long customerId;
    private BigDecimal amount;
    private String tenant;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getTenant() { return tenant; }
    public void setTenant(String tenant) { this.tenant = tenant; }
}


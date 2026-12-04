package com.psi.Bijuli_Workspace.platform.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PlatformTenantPaymentRequest {
    private String dateBs;
    public String getDateBs() { return dateBs; }
    public void setDateBs(String dateBs) { this.dateBs = dateBs; }
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String description;
    private String reference;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}

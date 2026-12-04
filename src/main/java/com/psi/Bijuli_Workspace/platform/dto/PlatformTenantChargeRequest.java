package com.psi.Bijuli_Workspace.platform.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PlatformTenantChargeRequest {
    private String dateBs;
    private Long chargeTypeId;
    private String reference;
    private String fromMonthBs;
    private String toMonthBs;
    private BigDecimal monthlyRate;
    public String getDateBs() { return dateBs; }
    public void setDateBs(String dateBs) { this.dateBs = dateBs; }
    public Long getChargeTypeId() { return chargeTypeId; }
    public void setChargeTypeId(Long chargeTypeId) { this.chargeTypeId = chargeTypeId; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getFromMonthBs() { return fromMonthBs; }
    public void setFromMonthBs(String fromMonthBs) { this.fromMonthBs = fromMonthBs; }
    public String getToMonthBs() { return toMonthBs; }
    public void setToMonthBs(String toMonthBs) { this.toMonthBs = toMonthBs; }
    public BigDecimal getMonthlyRate() { return monthlyRate; }
    public void setMonthlyRate(BigDecimal monthlyRate) { this.monthlyRate = monthlyRate; }
    private String description;
    private BigDecimal amount;
    private LocalDate chargeDate;

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getChargeDate() { return chargeDate; }
    public void setChargeDate(LocalDate chargeDate) { this.chargeDate = chargeDate; }
}

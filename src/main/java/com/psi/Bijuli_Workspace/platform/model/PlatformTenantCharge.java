package com.psi.Bijuli_Workspace.platform.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import com.psi.Bijuli_Workspace.utils.BSDateConverter;

public class PlatformTenantCharge {
    private Long chargeTypeId;
    private String reference;
    private String fromMonthBs;
    private String toMonthBs;
    private BigDecimal monthlyRate;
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
    private Long id;
    private String tenantIdentifier;
    private String description;
    private BigDecimal amount;
    private LocalDate chargeDate;
    private OffsetDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantIdentifier() { return tenantIdentifier; }
    public void setTenantIdentifier(String tenantIdentifier) { this.tenantIdentifier = tenantIdentifier; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getChargeDate() { return chargeDate; }
    public void setChargeDate(LocalDate chargeDate) { this.chargeDate = chargeDate; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public String getDateBs() {
        return chargeDate == null ? null : BSDateConverter.convertADToBSString(chargeDate);
    }
}

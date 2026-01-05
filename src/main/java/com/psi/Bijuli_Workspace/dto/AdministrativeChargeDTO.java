package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class AdministrativeChargeDTO {
    private Long customerId;
    private String description;
    private BigDecimal amount;

    private Boolean penaltyApplicable;

    // Getters and Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Boolean isPenaltyApplicable() { return penaltyApplicable; }
    public void setPenaltyApplicable(Boolean penaltyApplicable) { this.penaltyApplicable = penaltyApplicable; }
}

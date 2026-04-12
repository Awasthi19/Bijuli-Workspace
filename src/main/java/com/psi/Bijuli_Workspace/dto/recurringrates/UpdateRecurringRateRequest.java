package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;

public class UpdateRecurringRateRequest {
    private String description;
    private BigDecimal baseAmount;
    private Boolean active;
    private Boolean penaltyApplicable;
    private String executionMonths;
    private int bsExecutionDay;

    // Getters and Setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public void setBaseAmount(BigDecimal baseAmount) {
        this.baseAmount = baseAmount;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getPenaltyApplicable() {
        return penaltyApplicable;
    }

    public void setPenaltyApplicable(Boolean penaltyApplicable) {
        this.penaltyApplicable = penaltyApplicable;
    }

    public String getExecutionMonths() {
        return executionMonths;
    }

    public void setExecutionMonths(String executionMonths) {
        this.executionMonths = executionMonths;
    }

    public int getBsExecutionDay() {
        return bsExecutionDay;
    }

    public void setBsExecutionDay(int bsExecutionDay) {
        this.bsExecutionDay = bsExecutionDay;
    }
}

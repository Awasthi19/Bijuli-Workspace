package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateRecurringRateRequest {
    @NotBlank(message = "Description is required")
    private String description;

    private BigDecimal baseAmount;

    @NotNull(message = "Active status is required")
    private Boolean active = true;

    @NotNull(message = "Penalty applicable status is required")
    private Boolean penaltyApplicable = false;

    @NotBlank(message = "Execution months is required")
    private String executionMonths;

    @NotNull(message = "BS execution day is required")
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

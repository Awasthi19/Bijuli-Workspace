package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class RecurringRateDTO {
    private Long id;
    private String description;
    private BigDecimal baseAmount;
    private boolean active;
    private boolean penaltyApplicable;
    private String executionMonths;
    private int bsExecutionDay;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private List<RecurringRateSlabDTO> slabs;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isPenaltyApplicable() {
        return penaltyApplicable;
    }

    public void setPenaltyApplicable(boolean penaltyApplicable) {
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

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    public List<RecurringRateSlabDTO> getSlabs() {
        return slabs;
    }

    public void setSlabs(List<RecurringRateSlabDTO> slabs) {
        this.slabs = slabs;
    }
}

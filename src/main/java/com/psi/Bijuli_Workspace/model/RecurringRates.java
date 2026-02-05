package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "recurring_rates")
public class RecurringRates {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    @Column(name = "base_amount", nullable = true)
    private BigDecimal baseAmount;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private boolean isPenaltyApplicable = false;

    @Column(name = "interval_in_months", nullable = false)
    private int intervalInMonths;

    @Column(name = "bs_execution_day", nullable = false)
    private int bsExecutionDay;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @OneToMany(mappedBy = "recurringRate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecurringRateSlab> slabs;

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

    public int getIntervalInMonths() {
        return intervalInMonths;
    }

    public void setIntervalInMonths(int intervalInMonths) {
        this.intervalInMonths = intervalInMonths;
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

    public boolean isPenaltyApplicable() {
        return isPenaltyApplicable;
    }

    public void setPenaltyApplicable(boolean isPenaltyApplicable) {
        this.isPenaltyApplicable = isPenaltyApplicable;
    }
}
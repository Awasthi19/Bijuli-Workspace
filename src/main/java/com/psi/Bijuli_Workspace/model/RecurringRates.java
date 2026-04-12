package com.psi.Bijuli_Workspace.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    @Column(name = "execution_months", nullable = false)
    private String executionMonths; // e.g. "1,2,3,4,5,6,7,8,9,10,11,12"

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

    public String getExecutionMonths() {
        return executionMonths;
    }

    public void setExecutionMonths(String executionMonths) {
        this.executionMonths = executionMonths;
    }

    public Set<Integer> getExecutionMonthSet() {
        if (executionMonths == null || executionMonths.isBlank())
            return Set.of();
        Set<Integer> set = new HashSet<>();
        for (String part : executionMonths.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty())
                set.add(Integer.valueOf(trimmed));
        }
        return set;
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
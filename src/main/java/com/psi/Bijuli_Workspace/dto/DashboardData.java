
package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardData {
    private BigDecimal advance; // Positive balance
    private BigDecimal due; // Negative balance (as positive amount owed)
    private BigDecimal applicablePenalty;
    private Long totalCustomers;
    private Long totalUnitConsumption;
    private List<Long> monthlyUnitConsumption;

    public DashboardData() {
    }

    public BigDecimal getAdvance() {
        return advance;
    }

    public BigDecimal getDue() {
        return due;
    }

    public BigDecimal getApplicablePenalty() {
        return applicablePenalty;
    }

    public Long getTotalCustomers() {
        return totalCustomers;
    }

    // Setters
    public void setAdvance(BigDecimal advance) {
        this.advance = advance;
    }

    public void setDue(BigDecimal due) {
        this.due = due;
    }

    public void setApplicablePenalty(BigDecimal applicablePenalty) {
        this.applicablePenalty = applicablePenalty;
    }

    public void setTotalCustomers(Long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public Long getTotalUnitConsumption() {
        return totalUnitConsumption;
    }

    public void setTotalUnitConsumption(Long totalUnitConsumption) {
        this.totalUnitConsumption = totalUnitConsumption;
    }

    public List<Long> getMonthlyUnitConsumption() {
        return monthlyUnitConsumption;
    }

    public void setMonthlyUnitConsumption(List<Long> monthlyUnitConsumption) {
        this.monthlyUnitConsumption = monthlyUnitConsumption;
    }
    
}

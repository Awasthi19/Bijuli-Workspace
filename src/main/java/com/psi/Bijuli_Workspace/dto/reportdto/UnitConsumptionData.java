package com.psi.Bijuli_Workspace.dto.reportdto;

import java.util.List;

public class UnitConsumptionData {
    private Long totalUnits;
    private List<Long> monthlyConsumption;

    public Long getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(Long totalUnits) {
        this.totalUnits = totalUnits;
    }

    public List<Long> getMonthlyConsumption() {
        return monthlyConsumption;
    }

    public void setMonthlyConsumption(List<Long> monthlyConsumption) {
        this.monthlyConsumption = monthlyConsumption;
    }
}

package com.psi.Bijuli_Workspace.dto.reportdto;

public class MonthlyRange {
    private String startDate;
    private String endDate;

    // Constructor
    public MonthlyRange(String startDate, String endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters and setters
    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}


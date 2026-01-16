package com.psi.Bijuli_Workspace.accounting.dto.report;

public class FinancialYearUpdateRequest {

    private String startDateBs;
    private String endDateBs;
    private Integer bsYear;

    // Constructor

    public FinancialYearUpdateRequest() {
    }

    public FinancialYearUpdateRequest(String startDateBs, String endDateBs, Integer bsYear) {
        this.startDateBs = startDateBs;
        this.endDateBs = endDateBs;
        this.bsYear = bsYear;
    }

    // getters & setters

    public String getStartDateBs() {
        return startDateBs;
    }
    public void setStartDateBs(String startDateBs) {
        this.startDateBs = startDateBs;
    }
    public String getEndDateBs() {
        return endDateBs;
    }
    public void setEndDateBs(String endDateBs) {
        this.endDateBs = endDateBs;
    }
    public Integer getBsYear() {
        return bsYear;
    }
    public void setBsYear(Integer bsYear) {
        this.bsYear = bsYear;
    }

}


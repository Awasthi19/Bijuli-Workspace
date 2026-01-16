package com.psi.Bijuli_Workspace.accounting.dto.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateFinancialYearRequest {

    @NotNull
    private Integer bsYear;

    @NotBlank
    private String startDateBs;

    @NotBlank
    private String endDateBs;

    // -------- Constructors --------
    public CreateFinancialYearRequest() {
    }

    public CreateFinancialYearRequest(Integer bsYear, String startDateBs,
            String endDateBs) {
        this.bsYear = bsYear;
        this.startDateBs = startDateBs;
        this.endDateBs = endDateBs;
    }

    // -------- Getters & Setters --------

    public Integer getBsYear() {
        return bsYear;
    }
    public void setBsYear(Integer bsYear) {
        this.bsYear = bsYear;
    }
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
    
}

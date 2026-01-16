package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.time.LocalDate;

import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;

public class FinancialYearResponse {

    private Long id;

    private Integer bsYear;          // 2082
    private String fiscalYear;       // 2082/83

    private String startDateBs;      // 2082-01-01
    private String endDateBs;        // 2082-12-30

    private LocalDate startDateAd;   // stored truth
    private LocalDate endDateAd;

    private FinancialYearStatus status;

    public FinancialYearResponse(
            Long id,
            Integer bsYear,
            String fiscalYear,
            String startDateBs,
            String endDateBs,
            LocalDate startDateAd,
            LocalDate endDateAd,
            FinancialYearStatus status
    ) {
        this.id = id;
        this.bsYear = bsYear;
        this.fiscalYear = fiscalYear;
        this.startDateBs = startDateBs;
        this.endDateBs = endDateBs;
        this.startDateAd = startDateAd;
        this.endDateAd = endDateAd;
        this.status = status;
    }

    public Long getId() { return id; }
    public Integer getBsYear() { return bsYear; }
    public String getFiscalYear() { return fiscalYear; }
    public String getStartDateBs() { return startDateBs; }
    public String getEndDateBs() { return endDateBs; }
    public LocalDate getStartDateAd() { return startDateAd; }
    public LocalDate getEndDateAd() { return endDateAd; }
    public FinancialYearStatus getStatus() { return status; }

    public void setId(Long id) { this.id = id; }
    public void setBsYear(Integer bsYear) { this.bsYear = bsYear; }
    public void setFiscalYear(String fiscalYear) { this.fiscalYear = fiscalYear; }
    public void setStartDateBs(String startDateBs) { this.startDateBs = startDateBs; }
    public void setEndDateBs(String endDateBs) { this.endDateBs = endDateBs; }
    public void setStartDateAd(LocalDate startDateAd) { this.startDateAd = startDateAd; }
    public void setEndDateAd(LocalDate endDateAd) { this.endDateAd = endDateAd; }
    public void setStatus(FinancialYearStatus status) { this.status = status; }
    
}

package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.math.BigDecimal;

public class AccountOpeningBalanceDTO {

    private Long id;
    private Long accountId;
    private String accountName;
    private Long financialYearId;
    private Integer bsYear;
    private BigDecimal openingBalance;

    private String fiscalYearLabel;

    // getters & setters

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getAccountId() {
        return accountId;
    }
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
    public String getAccountName() {
        return accountName;
    }
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    public Long getFinancialYearId() {
        return financialYearId;
    }
    public void setFinancialYearId(Long financialYearId) {
        this.financialYearId = financialYearId;
    }
    public Integer getBsYear() {
        return bsYear;
    }
    public void setBsYear(Integer bsYear) {
        this.bsYear = bsYear;
    }
    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }

    public String getFiscalYearLabel() {
        return fiscalYearLabel;
    }

    public void setFiscalYearLabel(String fiscalYearLabel) {
        this.fiscalYearLabel = fiscalYearLabel;
    }
    
    
}

package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class CreateOpeningBalanceRequest {

    @NotNull
    private Long accountId;

    @NotNull
    private Long financialYearId;

    @NotNull
    private BigDecimal openingBalance;

    // getters & setters

    public Long getAccountId() {
        return accountId;
    }
    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }
    public Long getFinancialYearId() {
        return financialYearId;
    }
    public void setFinancialYearId(Long financialYearId) {
        this.financialYearId = financialYearId;
    }
    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }
    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
    
}

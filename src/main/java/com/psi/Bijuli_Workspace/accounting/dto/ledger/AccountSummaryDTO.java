package com.psi.Bijuli_Workspace.accounting.dto.ledger;

import java.math.BigDecimal;

public class AccountSummaryDTO {

    private BigDecimal assetTotal;
    private BigDecimal liabilityTotal;
    private BigDecimal incomeTotal;
    private BigDecimal expenseTotal;
    private Integer totalAccounts;

    // -------- Constructors --------

    public AccountSummaryDTO() {
    }

    public AccountSummaryDTO(BigDecimal assetTotal, BigDecimal liabilityTotal,
                             BigDecimal incomeTotal, BigDecimal expenseTotal,
                             Integer totalAccounts) {
        this.assetTotal = assetTotal;
        this.liabilityTotal = liabilityTotal;
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.totalAccounts = totalAccounts;
    }

    // -------- Getters & Setters --------

    public BigDecimal getAssetTotal() {
        return assetTotal;
    }

    public void setAssetTotal(BigDecimal assetTotal) {
        this.assetTotal = assetTotal;
    }

    public BigDecimal getLiabilityTotal() {
        return liabilityTotal;
    }

    public void setLiabilityTotal(BigDecimal liabilityTotal) {
        this.liabilityTotal = liabilityTotal;
    }

    public BigDecimal getIncomeTotal() {
        return incomeTotal;
    }

    public void setIncomeTotal(BigDecimal incomeTotal) {
        this.incomeTotal = incomeTotal;
    }

    public BigDecimal getExpenseTotal() {
        return expenseTotal;
    }

    public void setExpenseTotal(BigDecimal expenseTotal) {
        this.expenseTotal = expenseTotal;
    }

    public Integer getTotalAccounts() {
        return totalAccounts;
    }

    public void setTotalAccounts(Integer totalAccounts) {
        this.totalAccounts = totalAccounts;
    }
}

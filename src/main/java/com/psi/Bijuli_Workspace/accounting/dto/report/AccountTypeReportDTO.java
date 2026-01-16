package com.psi.Bijuli_Workspace.accounting.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

public class AccountTypeReportDTO {
    private AccountType accountType;
    private String accountTypeName;
    private String financialYearLabel;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<AccountReportData> accounts;
    private BigDecimal grandTotalDebit;
    private BigDecimal grandTotalCredit;
    private BigDecimal grandTotalBalance;

    // Getters and Setters
    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }
    
    public String getAccountTypeName() { return accountTypeName; }
    public void setAccountTypeName(String accountTypeName) { this.accountTypeName = accountTypeName; }
    
    public String getFinancialYearLabel() { return financialYearLabel; }
    public void setFinancialYearLabel(String financialYearLabel) { this.financialYearLabel = financialYearLabel; }
    
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    
    public List<AccountReportData> getAccounts() { return accounts; }
    public void setAccounts(List<AccountReportData> accounts) { this.accounts = accounts; }
    
    public BigDecimal getGrandTotalDebit() { return grandTotalDebit; }
    public void setGrandTotalDebit(BigDecimal grandTotalDebit) { this.grandTotalDebit = grandTotalDebit; }
    
    public BigDecimal getGrandTotalCredit() { return grandTotalCredit; }
    public void setGrandTotalCredit(BigDecimal grandTotalCredit) { this.grandTotalCredit = grandTotalCredit; }
    
    public BigDecimal getGrandTotalBalance() { return grandTotalBalance; }
    public void setGrandTotalBalance(BigDecimal grandTotalBalance) { this.grandTotalBalance = grandTotalBalance; }
}

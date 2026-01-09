package com.psi.Bijuli_Workspace.accounting.dto.report;

import java.math.BigDecimal;
import java.util.List;

public class AccountReportData {
    private Long accountId;
    private String accountCode;
    private String accountName;
    private Long parentAccountId;
    private String parentAccountName;
    private boolean hasSubAccounts;
    private BigDecimal openingBalance;
    private List<VoucherEntryData> entries;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal closingBalance;

    // Getters and Setters
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    
    public String getAccountCode() { return accountCode; }
    public void setAccountCode(String accountCode) { this.accountCode = accountCode; }
    
    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }
    
    public Long getParentAccountId() { return parentAccountId; }
    public void setParentAccountId(Long parentAccountId) { this.parentAccountId = parentAccountId; }
    
    public String getParentAccountName() { return parentAccountName; }
    public void setParentAccountName(String parentAccountName) { this.parentAccountName = parentAccountName; }
    
    public boolean isHasSubAccounts() { return hasSubAccounts; }
    public void setHasSubAccounts(boolean hasSubAccounts) { this.hasSubAccounts = hasSubAccounts; }
    
    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }
    
    public List<VoucherEntryData> getEntries() { return entries; }
    public void setEntries(List<VoucherEntryData> entries) { this.entries = entries; }
    
    public BigDecimal getTotalDebit() { return totalDebit; }
    public void setTotalDebit(BigDecimal totalDebit) { this.totalDebit = totalDebit; }
    
    public BigDecimal getTotalCredit() { return totalCredit; }
    public void setTotalCredit(BigDecimal totalCredit) { this.totalCredit = totalCredit; }
    
    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }
}


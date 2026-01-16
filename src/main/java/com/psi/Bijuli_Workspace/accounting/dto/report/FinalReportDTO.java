package com.psi.Bijuli_Workspace.accounting.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

public class FinalReportDTO {
    
    private AccountType accountType;
    private String accountTypeNepali;
    private String accountTypeEnglish;
    private Long financialYearId;
    private String fiscalYearLabel;
    
    // Both BS and AD dates
    private String startDateBs;
    private LocalDate startDateAd;
    private String endDateBs;
    private LocalDate endDateAd;
    private String reportGeneratedDateBs;
    private LocalDate reportGeneratedDateAd;
    
    private BigDecimal totalOpeningBalance;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal totalClosingBalance;
    
    private Integer totalAccountsCount;
    private Integer leafAccountsCount;
    private Integer activeAccountsCount;
    
    private List<AccountReportDetailDTO> accounts;
    
    // Nested DTO for individual account details
    public static class AccountReportDetailDTO {
        private Long accountId;
        private String accountCode;
        private String accountName;
        private Integer formNo;
        private Boolean active;
        private Long parentAccountId;
        private String parentAccountName;
        private Boolean hasSubAccounts;
        private Integer level; // Hierarchy level
        private String fullPath; // Full account path
        
        private BigDecimal openingBalance;
        private BigDecimal totalDebit;
        private BigDecimal totalCredit;
        private BigDecimal closingBalance;
        
        private Integer transactionCount;
        private String firstTransactionDateBs;
        private LocalDate firstTransactionDateAd;
        private String lastTransactionDateBs;
        private LocalDate lastTransactionDateAd;
        
        private List<VoucherEntryDetailDTO> voucherEntries;
        
        // Getters and Setters
        public Long getAccountId() {
            return accountId;
        }
        
        public void setAccountId(Long accountId) {
            this.accountId = accountId;
        }
        
        public String getAccountCode() {
            return accountCode;
        }
        
        public void setAccountCode(String accountCode) {
            this.accountCode = accountCode;
        }
        
        public String getAccountName() {
            return accountName;
        }
        
        public void setAccountName(String accountName) {
            this.accountName = accountName;
        }
        
        public Integer getFormNo() {
            return formNo;
        }
        
        public void setFormNo(Integer formNo) {
            this.formNo = formNo;
        }
        
        public Boolean getActive() {
            return active;
        }
        
        public void setActive(Boolean active) {
            this.active = active;
        }
        
        public Long getParentAccountId() {
            return parentAccountId;
        }
        
        public void setParentAccountId(Long parentAccountId) {
            this.parentAccountId = parentAccountId;
        }
        
        public String getParentAccountName() {
            return parentAccountName;
        }
        
        public void setParentAccountName(String parentAccountName) {
            this.parentAccountName = parentAccountName;
        }
        
        public Boolean getHasSubAccounts() {
            return hasSubAccounts;
        }
        
        public void setHasSubAccounts(Boolean hasSubAccounts) {
            this.hasSubAccounts = hasSubAccounts;
        }
        
        public Integer getLevel() {
            return level;
        }
        
        public void setLevel(Integer level) {
            this.level = level;
        }
        
        public String getFullPath() {
            return fullPath;
        }
        
        public void setFullPath(String fullPath) {
            this.fullPath = fullPath;
        }
        
        public BigDecimal getOpeningBalance() {
            return openingBalance;
        }
        
        public void setOpeningBalance(BigDecimal openingBalance) {
            this.openingBalance = openingBalance;
        }
        
        public BigDecimal getTotalDebit() {
            return totalDebit;
        }
        
        public void setTotalDebit(BigDecimal totalDebit) {
            this.totalDebit = totalDebit;
        }
        
        public BigDecimal getTotalCredit() {
            return totalCredit;
        }
        
        public void setTotalCredit(BigDecimal totalCredit) {
            this.totalCredit = totalCredit;
        }
        
        public BigDecimal getClosingBalance() {
            return closingBalance;
        }
        
        public void setClosingBalance(BigDecimal closingBalance) {
            this.closingBalance = closingBalance;
        }
        
        public Integer getTransactionCount() {
            return transactionCount;
        }
        
        public void setTransactionCount(Integer transactionCount) {
            this.transactionCount = transactionCount;
        }
        
        public String getFirstTransactionDateBs() {
            return firstTransactionDateBs;
        }
        
        public void setFirstTransactionDateBs(String firstTransactionDateBs) {
            this.firstTransactionDateBs = firstTransactionDateBs;
        }
        
        public LocalDate getFirstTransactionDateAd() {
            return firstTransactionDateAd;
        }
        
        public void setFirstTransactionDateAd(LocalDate firstTransactionDateAd) {
            this.firstTransactionDateAd = firstTransactionDateAd;
        }
        
        public String getLastTransactionDateBs() {
            return lastTransactionDateBs;
        }
        
        public void setLastTransactionDateBs(String lastTransactionDateBs) {
            this.lastTransactionDateBs = lastTransactionDateBs;
        }
        
        public LocalDate getLastTransactionDateAd() {
            return lastTransactionDateAd;
        }
        
        public void setLastTransactionDateAd(LocalDate lastTransactionDateAd) {
            this.lastTransactionDateAd = lastTransactionDateAd;
        }
        
        public List<VoucherEntryDetailDTO> getVoucherEntries() {
            return voucherEntries;
        }
        
        public void setVoucherEntries(List<VoucherEntryDetailDTO> voucherEntries) {
            this.voucherEntries = voucherEntries;
        }
    }
    
    // Nested DTO for voucher entry details
    public static class VoucherEntryDetailDTO {
        private Long entryId;
        private Long voucherId;
        private String voucherNo;
        private String voucherDateBs;
        private LocalDate voucherDateAd;
        private String voucherDescription;
        private String voucherStatus;
        private BigDecimal debit;
        private BigDecimal credit;
        private BigDecimal balance; // Running balance after this entry
        private String remarks;
        
        // Getters and Setters
        public Long getEntryId() {
            return entryId;
        }
        
        public void setEntryId(Long entryId) {
            this.entryId = entryId;
        }
        
        public Long getVoucherId() {
            return voucherId;
        }
        
        public void setVoucherId(Long voucherId) {
            this.voucherId = voucherId;
        }
        
        public String getVoucherNo() {
            return voucherNo;
        }
        
        public void setVoucherNo(String voucherNo) {
            this.voucherNo = voucherNo;
        }
        
        public String getVoucherDateBs() {
            return voucherDateBs;
        }
        
        public void setVoucherDateBs(String voucherDateBs) {
            this.voucherDateBs = voucherDateBs;
        }
        
        public LocalDate getVoucherDateAd() {
            return voucherDateAd;
        }
        
        public void setVoucherDateAd(LocalDate voucherDateAd) {
            this.voucherDateAd = voucherDateAd;
        }
        
        public String getVoucherDescription() {
            return voucherDescription;
        }
        
        public void setVoucherDescription(String voucherDescription) {
            this.voucherDescription = voucherDescription;
        }
        
        public String getVoucherStatus() {
            return voucherStatus;
        }
        
        public void setVoucherStatus(String voucherStatus) {
            this.voucherStatus = voucherStatus;
        }
        
        public BigDecimal getDebit() {
            return debit;
        }
        
        public void setDebit(BigDecimal debit) {
            this.debit = debit;
        }
        
        public BigDecimal getCredit() {
            return credit;
        }
        
        public void setCredit(BigDecimal credit) {
            this.credit = credit;
        }
        
        public BigDecimal getBalance() {
            return balance;
        }
        
        public void setBalance(BigDecimal balance) {
            this.balance = balance;
        }
        
        public String getRemarks() {
            return remarks;
        }
        
        public void setRemarks(String remarks) {
            this.remarks = remarks;
        }
    }
    
    // Main DTO Getters and Setters
    public AccountType getAccountType() {
        return accountType;
    }
    
    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
    
    public String getAccountTypeNepali() {
        return accountTypeNepali;
    }
    
    public void setAccountTypeNepali(String accountTypeNepali) {
        this.accountTypeNepali = accountTypeNepali;
    }
    
    public String getAccountTypeEnglish() {
        return accountTypeEnglish;
    }
    
    public void setAccountTypeEnglish(String accountTypeEnglish) {
        this.accountTypeEnglish = accountTypeEnglish;
    }
    
    public Long getFinancialYearId() {
        return financialYearId;
    }
    
    public void setFinancialYearId(Long financialYearId) {
        this.financialYearId = financialYearId;
    }
    
    public String getFiscalYearLabel() {
        return fiscalYearLabel;
    }
    
    public void setFiscalYearLabel(String fiscalYearLabel) {
        this.fiscalYearLabel = fiscalYearLabel;
    }
    
    public String getStartDateBs() {
        return startDateBs;
    }
    
    public void setStartDateBs(String startDateBs) {
        this.startDateBs = startDateBs;
    }
    
    public LocalDate getStartDateAd() {
        return startDateAd;
    }
    
    public void setStartDateAd(LocalDate startDateAd) {
        this.startDateAd = startDateAd;
    }
    
    public String getEndDateBs() {
        return endDateBs;
    }
    
    public void setEndDateBs(String endDateBs) {
        this.endDateBs = endDateBs;
    }
    
    public LocalDate getEndDateAd() {
        return endDateAd;
    }
    
    public void setEndDateAd(LocalDate endDateAd) {
        this.endDateAd = endDateAd;
    }
    
    public String getReportGeneratedDateBs() {
        return reportGeneratedDateBs;
    }
    
    public void setReportGeneratedDateBs(String reportGeneratedDateBs) {
        this.reportGeneratedDateBs = reportGeneratedDateBs;
    }
    
    public LocalDate getReportGeneratedDateAd() {
        return reportGeneratedDateAd;
    }
    
    public void setReportGeneratedDateAd(LocalDate reportGeneratedDateAd) {
        this.reportGeneratedDateAd = reportGeneratedDateAd;
    }
    
    public BigDecimal getTotalOpeningBalance() {
        return totalOpeningBalance;
    }
    
    public void setTotalOpeningBalance(BigDecimal totalOpeningBalance) {
        this.totalOpeningBalance = totalOpeningBalance;
    }
    
    public BigDecimal getTotalDebit() {
        return totalDebit;
    }
    
    public void setTotalDebit(BigDecimal totalDebit) {
        this.totalDebit = totalDebit;
    }
    
    public BigDecimal getTotalCredit() {
        return totalCredit;
    }
    
    public void setTotalCredit(BigDecimal totalCredit) {
        this.totalCredit = totalCredit;
    }
    
    public BigDecimal getTotalClosingBalance() {
        return totalClosingBalance;
    }
    
    public void setTotalClosingBalance(BigDecimal totalClosingBalance) {
        this.totalClosingBalance = totalClosingBalance;
    }
    
    public Integer getTotalAccountsCount() {
        return totalAccountsCount;
    }
    
    public void setTotalAccountsCount(Integer totalAccountsCount) {
        this.totalAccountsCount = totalAccountsCount;
    }
    
    public Integer getLeafAccountsCount() {
        return leafAccountsCount;
    }
    
    public void setLeafAccountsCount(Integer leafAccountsCount) {
        this.leafAccountsCount = leafAccountsCount;
    }
    
    public Integer getActiveAccountsCount() {
        return activeAccountsCount;
    }
    
    public void setActiveAccountsCount(Integer activeAccountsCount) {
        this.activeAccountsCount = activeAccountsCount;
    }
    
    public List<AccountReportDetailDTO> getAccounts() {
        return accounts;
    }
    
    public void setAccounts(List<AccountReportDetailDTO> accounts) {
        this.accounts = accounts;
    }
}
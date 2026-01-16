package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import java.math.BigDecimal;

public class VoucherEntryDTO {

    private Long id;
    private Long accountId;
    private String accountCode;
    private String accountName;
    private BigDecimal debit;
    private BigDecimal credit;
    private String remarks;

    private String accountTypeNepaliName;

    // -------- Constructors --------

    public VoucherEntryDTO() {
    }

    public VoucherEntryDTO(Long id, Long accountId, String accountCode,
                           String accountName, BigDecimal debit,
                           BigDecimal credit, String remarks, String accountTypeNepaliName) {
        this.id = id;
        this.accountId = accountId;
        this.accountCode = accountCode;
        this.accountName = accountName;
        this.debit = debit;
        this.credit = credit;
        this.remarks = remarks;
        this.accountTypeNepaliName = accountTypeNepaliName;
    }

    // -------- Getters & Setters --------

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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getAccountTypeNepaliName() {
        return accountTypeNepaliName;
    }

    public void setAccountTypeNepaliName(String accountTypeNepaliName) {
        this.accountTypeNepaliName = accountTypeNepaliName;
    }
}


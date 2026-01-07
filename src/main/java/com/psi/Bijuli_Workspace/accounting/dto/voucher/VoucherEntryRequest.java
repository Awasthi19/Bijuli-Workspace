package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class VoucherEntryRequest {

    @NotNull(message = "Account ID is required")
    private Long accountId;

    @NotNull(message = "Debit amount is required")
    private BigDecimal debit;

    @NotNull(message = "Credit amount is required")
    private BigDecimal credit;

    private String remarks;

    // -------- Constructors --------

    public VoucherEntryRequest() {
    }

    public VoucherEntryRequest(Long accountId, BigDecimal debit,
                               BigDecimal credit, String remarks) {
        this.accountId = accountId;
        this.debit = debit;
        this.credit = credit;
        this.remarks = remarks;
    }

    // -------- Getters & Setters --------

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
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
}


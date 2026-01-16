package com.psi.Bijuli_Workspace.accounting.dto.ledger;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;

public class LedgerEntryDTO {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private String dateBs;

    private String voucherNo;
    private String description;
    private BigDecimal debit;
    private BigDecimal credit;
    private BigDecimal balance;

    // -------- Constructors --------

    public LedgerEntryDTO() {
    }

    public LedgerEntryDTO(LocalDate date, String voucherNo, String description,
            BigDecimal debit, BigDecimal credit,
            BigDecimal balance) {
        this.date = date;
        this.voucherNo = voucherNo;
        this.description = description;
        this.debit = debit;
        this.credit = credit;
        this.balance = balance;
    }

    // -------- Getters & Setters --------

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDateBs() {
        return dateBs;
    }

    public void setDateBs(String dateBs) {
        this.dateBs = dateBs;
    }

    public String getVoucherNo() {
        return voucherNo;
    }

    public void setVoucherNo(String voucherNo) {
        this.voucherNo = voucherNo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
}

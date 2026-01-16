package com.psi.Bijuli_Workspace.accounting.dto.ledger;

import java.math.BigDecimal;
import java.util.List;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountDTO;

public class LedgerDTO {

    private AccountDTO account;
    private String fiscalYearLabel;
    private List<LedgerEntryDTO> entries;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;

    // -------- Constructors --------

    public LedgerDTO() {
    }

    public LedgerDTO(AccountDTO account, List<LedgerEntryDTO> entries,
                     BigDecimal totalDebit, BigDecimal totalCredit,
                     BigDecimal openingBalance, BigDecimal closingBalance) {
        this.account = account;
        this.entries = entries;
        this.totalDebit = totalDebit;
        this.totalCredit = totalCredit;
        this.openingBalance = openingBalance;
        this.closingBalance = closingBalance;
    }

    // -------- Getters & Setters --------

    public AccountDTO getAccount() {
        return account;
    }

    public void setAccount(AccountDTO account) {
        this.account = account;
    }

    public List<LedgerEntryDTO> getEntries() {
        return entries;
    }

    public void setEntries(List<LedgerEntryDTO> entries) {
        this.entries = entries;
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

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }

    public BigDecimal getClosingBalance() {
        return closingBalance;
    }

    public void setClosingBalance(BigDecimal closingBalance) {
        this.closingBalance = closingBalance;
    }

    public String getFiscalYearLabel() {
        return fiscalYearLabel;
    }
    public void setFiscalYearLabel(String fiscalYearLabel) {
        this.fiscalYearLabel = fiscalYearLabel;
    }
}


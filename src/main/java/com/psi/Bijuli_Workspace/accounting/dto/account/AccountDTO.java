package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.math.BigDecimal;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

public class AccountDTO {

    private Long id;
    private String code;
    private String name;
    private AccountType type;
    private Integer formNo;
    private Boolean active;
    private BigDecimal balance;

    // -------- Hierarchy Info --------
    private Long parentAccountId;
    private String parentAccountName;
    private Boolean hasSubAccounts;

    private String fiscalYearLabel;


    // -------- Constructors --------

    public AccountDTO() {
    }

    // -------- Getters & Setters --------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getFiscalYearLabel() {
        return fiscalYearLabel;
    }
    public void setFiscalYearLabel(String fiscalYearLabel) {
        this.fiscalYearLabel = fiscalYearLabel;
    }
}

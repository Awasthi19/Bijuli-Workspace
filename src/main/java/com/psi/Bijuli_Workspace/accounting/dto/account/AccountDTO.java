package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.math.BigDecimal;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AccountDTO {

    private Long id;

    @NotBlank(message = "Account code is required")
    @Pattern(
        regexp = "^[0-9A-Z-]+$",
        message = "Account code must be alphanumeric"
    )
    private String code;

    @NotBlank(message = "Account name is required")
    private String name;

    @NotNull(message = "Account type is required")
    private AccountType type;

    @NotNull(message = "Form number is required")
    private Integer formNo;

    private BigDecimal balance;

    private Boolean active;

    // -------- Constructors --------

    public AccountDTO() {
    }

    public AccountDTO(Long id, String code, String name,
                      AccountType type, Integer formNo,
                      BigDecimal balance, Boolean active) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.type = type;
        this.formNo = formNo;
        this.balance = balance;
        this.active = active;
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}

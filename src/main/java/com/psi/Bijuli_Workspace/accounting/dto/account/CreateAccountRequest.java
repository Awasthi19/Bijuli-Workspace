package com.psi.Bijuli_Workspace.accounting.dto.account;

import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CreateAccountRequest {

    @NotBlank(message = "Account code is required")
    @Pattern(
        regexp = "^[0-9A-Z-]+$",
        message = "Account code must be alphanumeric (uppercase, numbers, hyphen)"
    )
    private String code;

    @NotBlank(message = "Account name is required")
    private String name;

    @NotNull(message = "Account type is required")
    private AccountType type;

    @NotNull(message = "Form number is required")
    private Integer formNo;
    
    /**
     * Optional parent account (for account hierarchy)
     */
    private Long parentAccountId;

    // -------- Constructors --------

    public CreateAccountRequest() {
    }

    public CreateAccountRequest(
            String code,
            String name,
            AccountType type,
            Integer formNo,
            Long parentAccountId) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.formNo = formNo;
        this.parentAccountId = parentAccountId;
    }

    // -------- Getters & Setters --------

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

    public Long getParentAccountId() {
        return parentAccountId;
    }

    public void setParentAccountId(Long parentAccountId) {
        this.parentAccountId = parentAccountId;
    }
}

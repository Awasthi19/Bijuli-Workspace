package com.psi.Bijuli_Workspace.accounting.dto.account;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateAccountRequest {

    @Pattern(
        regexp = "^[0-9A-Z-]+$",
        message = "Account code must be alphanumeric (uppercase, numbers, hyphen)"
    )
    @Size(max = 20, message = "Account code must not exceed 20 characters")
    private String code;

    @NotBlank(message = "Account name is required")
    private String name;

    private AccountType type;
    private Boolean active;
    private Long parentAccountId;
    private boolean parentAccountIdProvided;

    // -------- Constructors --------

    public UpdateAccountRequest() {
    }

    public UpdateAccountRequest(String name, Boolean active) {
        this.name = name;
        this.active = active;
    }

    public UpdateAccountRequest(
            String code,
            String name,
            AccountType type,
            Boolean active,
            Long parentAccountId) {
        this.code = code;
        this.name = name;
        this.type = type;
        this.active = active;
        setParentAccountId(parentAccountId);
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
        this.parentAccountIdProvided = true;
    }

    @JsonIgnore
    public boolean isParentAccountIdProvided() {
        return parentAccountIdProvided;
    }
}

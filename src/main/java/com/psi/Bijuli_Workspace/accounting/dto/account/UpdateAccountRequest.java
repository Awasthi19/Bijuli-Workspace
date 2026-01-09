package com.psi.Bijuli_Workspace.accounting.dto.account;

import jakarta.validation.constraints.NotBlank;

public class UpdateAccountRequest {

    @NotBlank(message = "Account name is required")
    private String name;

    private Boolean active;

    private Long parentAccountId;

    // -------- Constructors --------

    public UpdateAccountRequest() {
    }

    public UpdateAccountRequest(String name, Boolean active, Long parentAccountId) {
        this.name = name;
        this.active = active;
        this.parentAccountId = parentAccountId;
    }

    // -------- Getters & Setters --------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
}

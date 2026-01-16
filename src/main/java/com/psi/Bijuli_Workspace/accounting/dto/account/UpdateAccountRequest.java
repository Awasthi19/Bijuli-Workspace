package com.psi.Bijuli_Workspace.accounting.dto.account;

import jakarta.validation.constraints.NotBlank;

public class UpdateAccountRequest {

    @NotBlank(message = "Account name is required")
    private String name;

    private Boolean active;

    // -------- Constructors --------

    public UpdateAccountRequest() {
    }

    public UpdateAccountRequest(String name, Boolean active) {
        this.name = name;
        this.active = active;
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
}

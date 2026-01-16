package com.psi.Bijuli_Workspace.accounting.dto.account;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class UpdateOpeningBalanceRequest {

    @NotNull
    private BigDecimal openingBalance;

    // getters & setters

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}
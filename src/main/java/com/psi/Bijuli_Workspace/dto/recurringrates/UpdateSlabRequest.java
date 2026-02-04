package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class UpdateSlabRequest {
    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    // Getters and Setters
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

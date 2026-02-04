package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class CreateSlabRequest {
    @NotNull(message = "Recurring rate ID is required")
    private Long recurringRateId;
    
    @NotNull(message = "Ampere rating ID is required")
    private Long ampereRatingId;
    
    @NotNull(message = "Customer type ID is required")
    private Long customerTypeId;
    
    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    // Getters and Setters
    public Long getRecurringRateId() {
        return recurringRateId;
    }

    public void setRecurringRateId(Long recurringRateId) {
        this.recurringRateId = recurringRateId;
    }

    public Long getAmpereRatingId() {
        return ampereRatingId;
    }

    public void setAmpereRatingId(Long ampereRatingId) {
        this.ampereRatingId = ampereRatingId;
    }

    public Long getCustomerTypeId() {
        return customerTypeId;
    }

    public void setCustomerTypeId(Long customerTypeId) {
        this.customerTypeId = customerTypeId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

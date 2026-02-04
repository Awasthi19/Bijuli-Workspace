package com.psi.Bijuli_Workspace.dto.recurringrates;

import java.math.BigDecimal;

public class RecurringRateSlabDTO {
    private Long id;
    private Long recurringRateId;
    private Long ampereRatingId;
    private String ampereRatingName;
    private Long customerTypeId;
    private String customerTypeName;
    private BigDecimal amount;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getAmpereRatingName() {
        return ampereRatingName;
    }

    public void setAmpereRatingName(String ampereRatingName) {
        this.ampereRatingName = ampereRatingName;
    }

    public Long getCustomerTypeId() {
        return customerTypeId;
    }

    public void setCustomerTypeId(Long customerTypeId) {
        this.customerTypeId = customerTypeId;
    }

    public String getCustomerTypeName() {
        return customerTypeName;
    }

    public void setCustomerTypeName(String customerTypeName) {
        this.customerTypeName = customerTypeName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

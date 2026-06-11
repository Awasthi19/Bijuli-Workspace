package com.psi.Bijuli_Workspace.dto.ratesetupdto;

import java.math.BigDecimal;

import com.psi.Bijuli_Workspace.model.RateType;

public class RateDTO {
    private Long id;
    private RateType rateType;
    private BigDecimal value;
    private Integer minThreshold;
    private Integer maxThreshold;
    private Long customerType;
    private Long ampereRating;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RateType getRateType() {
        return rateType;
    }

    public void setRateType(RateType rateType) {
        this.rateType = rateType;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public Integer getMinThreshold() {
        return minThreshold;
    }

    public void setMinThreshold(Integer minThreshold) {
        this.minThreshold = minThreshold;
    }

    public Integer getMaxThreshold() {
        return maxThreshold;
    }

    public void setMaxThreshold(Integer maxThreshold) {
        this.maxThreshold = maxThreshold;
    }

    public Long getCustomerType() {
        return customerType;
    }

    public void setCustomerType(Long customerType) {
        this.customerType = customerType;
    }

    public Long getAmpereRating() {
        return ampereRating;
    }

    public void setAmpereRating(Long ampereRating) {
        this.ampereRating = ampereRating;
    }

}
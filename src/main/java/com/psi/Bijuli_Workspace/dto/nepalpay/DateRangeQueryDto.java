package com.psi.Bijuli_Workspace.dto.nepalpay;

import jakarta.validation.constraints.NotBlank;

public class DateRangeQueryDto {
    @NotBlank
    private String fromDate; // Expected format: yyyy-MM-dd
    @NotBlank
    private String toDate; // Expected format: yyyy-MM-dd
    @NotBlank
    private String merchantId;
    @NotBlank
    private String acquirerId;

    // Default constructor
    public DateRangeQueryDto() {
    }

    // Getters and setters
    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getAcquirerId() {
        return acquirerId;
    }

    public void setAcquirerId(String acquirerId) {
        this.acquirerId = acquirerId;
    }
}

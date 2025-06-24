package com.psi.Bijuli_Workspace.dto.nepalpay;

import jakarta.validation.constraints.NotBlank;

public class DateRangeTransactionRequestDto {
    @NotBlank
    private String fromDate;
    @NotBlank
    private String toDate;

    // Default constructor
    public DateRangeTransactionRequestDto() {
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
}


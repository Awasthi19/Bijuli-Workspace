package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public class MeterReadingChargeDTO {
    private Long customerId;
    private int year;
    private String month;
    private BigDecimal currentReading;

    // Getters and Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public BigDecimal getCurrentReading() { return currentReading; }
    public void setCurrentReading(BigDecimal currentReading) { this.currentReading = currentReading; }
}

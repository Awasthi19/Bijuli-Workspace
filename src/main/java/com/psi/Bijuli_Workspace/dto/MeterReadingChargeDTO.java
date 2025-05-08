package com.psi.Bijuli_Workspace.dto;

public class MeterReadingChargeDTO {
    private Long customerId;
    private int reading;

    // Getters and Setters
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public int getReading() { return reading; }
    public void setReading(int reading) { this.reading = reading; }
}

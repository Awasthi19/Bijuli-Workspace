package com.psi.Bijuli_Workspace.dto;

public class MeterInfoDTO {
    private String customerNumber;
    private String newMeterSerial;
    private int newMeterInitialReading;
    private int previousMeterCurrentReading;
    
    // Constructor
    public MeterInfoDTO(String customerNumber,String newMeterSerial, int newMeterInitialReading, int previousMeterCurrentReading) {
        this.customerNumber = customerNumber;
        this.newMeterSerial = newMeterSerial;
        this.newMeterInitialReading = newMeterInitialReading;
        this.previousMeterCurrentReading = previousMeterCurrentReading;
    }
    // Getters and Setters

    public String getCustomerNumber() {
        return customerNumber;
    }
    public void setCustomerNumber(String customerNumber) {
        this.customerNumber = customerNumber;
    }

    public String getNewMeterSerial() {
        return newMeterSerial;
    }
    public void setNewMeterSerial(String newMeterSerial) {
        this.newMeterSerial = newMeterSerial;
    }
    public int getNewMeterInitialReading() {
        return newMeterInitialReading;
    }
    public void setNewMeterInitialReading(int newMeterInitialReading) {
        this.newMeterInitialReading = newMeterInitialReading;
    }
    public int getPreviousMeterCurrentReading() {
        return previousMeterCurrentReading;
    }
    public void setPreviousMeterCurrentReading(int previousMeterCurrentReading) {
        this.previousMeterCurrentReading = previousMeterCurrentReading;
    }   
}

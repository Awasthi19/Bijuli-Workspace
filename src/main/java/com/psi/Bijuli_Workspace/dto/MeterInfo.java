package com.psi.Bijuli_Workspace.dto;

public class MeterInfo {
    private String meterSerial;
    private String lastReadingUnit;

    // Constructor
    public MeterInfo(String meterSerial, String lastReadingUnit) {
        this.meterSerial = meterSerial;
        this.lastReadingUnit = lastReadingUnit;
    }
    // Getters and Setters
    public String getMeterSerial() {
        return meterSerial;
    }
    public void setMeterSerial(String meterSerial) {
        this.meterSerial = meterSerial;
    }
    public String getLastReadingUnit() {
        return lastReadingUnit;
    }
    public void setLastReadingUnit(String lastReadingUnit) {
        this.lastReadingUnit = lastReadingUnit;
    }
}

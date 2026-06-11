package com.psi.Bijuli_Workspace.dto.posdto.v2;

public class PosV2CustomerMeterDTO {
    private String serial;
    private int previousReading;

    public String getSerial() { return serial; }
    public void setSerial(String serial) { this.serial = serial; }

    public int getPreviousReading() { return previousReading; }
    public void setPreviousReading(int previousReading) { this.previousReading = previousReading; }
}

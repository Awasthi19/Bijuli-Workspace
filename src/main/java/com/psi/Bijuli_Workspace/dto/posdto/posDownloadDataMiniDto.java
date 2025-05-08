package com.psi.Bijuli_Workspace.dto.posdto;

import java.math.BigDecimal;

import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;

public class posDownloadDataMiniDto {
    private Long customerId;
    private String customerName;
    private String customerNo;
    private String meterSerial;
    private AmpereRatingDTO ampereRating;
    private CustomerTypeDTO customerType;
    private String mobileNumber;
    private int previousReading;
    private BigDecimal dueAmount;
    private BigDecimal advanceAmount;

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
    public String getCustomerName() {
        return customerName;
    }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    public String getCustomerNo() {
        return customerNo;
    }
    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }
    public String getMeterSerial() {
        return meterSerial;
    }
    public void setMeterSerial(String meterSerial) {
        this.meterSerial = meterSerial;
    }
    public AmpereRatingDTO getAmpereRating() {
        return ampereRating;
    }
    public void setAmpereRating(AmpereRatingDTO ampereRating) {
        this.ampereRating = ampereRating;
    }
    public CustomerTypeDTO getCustomerType() {
        return customerType;
    }
    public void setCustomerType(CustomerTypeDTO customerType) {
        this.customerType = customerType;
    }
    public String getMobileNumber() {
        return mobileNumber;
    }
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
    public int getPreviousReading() {
        return previousReading;
    }
    public void setPreviousReading(int previousReading) {
        this.previousReading = previousReading;
    }
    public BigDecimal getDueAmount() {
        return dueAmount;
    }
    public void setDueAmount(BigDecimal dueAmount) {
        this.dueAmount = dueAmount;
    }
    public BigDecimal getAdvanceAmount() {
        return advanceAmount;
    }
    public void setAdvanceAmount(BigDecimal advanceAmount) {
        this.advanceAmount = advanceAmount;
    }
}

package com.psi.Bijuli_Workspace.dto.reportdto;

import java.util.ArrayList;
import java.util.List;

public class MeterReadingDTO {
    private Long chargeId;
    private int year;
    private int month;
    private int previousReading;
    private int currentReading;
    private int consumptionUnits;
    private String uploadDate;
    private String verifiedDate;
    private String charges;
    private String invoiceNumber;
    private String taxableAmount;
    private String vatPercent;
    private String vatAmount;
    private List<String> receiptNumbers = new ArrayList<>();
    private String paid;
    
    public Long getChargeId() {
        return chargeId;
    }
    public void setChargeId(Long chargeId) {
        this.chargeId = chargeId;
    }

    public int getYear() {
        return year;
    }
    public void setYear(int year) {
        this.year = year;
    }
    
    public int getMonth() {
        return month;
    }
    public void setMonth(int month) {
        this.month = month;
    }
    
    public int getPreviousReading() {
        return previousReading;
    }
    public void setPreviousReading(int previousReading) {
        this.previousReading = previousReading;
    }
    
    public int getCurrentReading() {
        return currentReading;
    }
    public void setCurrentReading(int currentReading) {
        this.currentReading = currentReading;
    }
    
    public int getConsumptionUnits() {
        return consumptionUnits;
    }
    public void setConsumptionUnits(int consumptionUnits) {
        this.consumptionUnits = consumptionUnits;
    }
    
    public String getUploadDate() {
        return uploadDate;
    }
    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public String getVerifiedDate() {
        return verifiedDate;
    }
    public void setVerifiedDate(String verifiedDate) {
        this.verifiedDate = verifiedDate;
    }
    
    public String getCharges() {
        return charges;
    }
    public void setCharges(String charges) {
        this.charges = charges;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }
    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getTaxableAmount() {
        return taxableAmount;
    }
    public void setTaxableAmount(String taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public String getVatPercent() {
        return vatPercent;
    }
    public void setVatPercent(String vatPercent) {
        this.vatPercent = vatPercent;
    }

    public String getVatAmount() {
        return vatAmount;
    }
    public void setVatAmount(String vatAmount) {
        this.vatAmount = vatAmount;
    }
    
    public List<String> getReceiptNumbers() {
        return receiptNumbers;
    }
    public void setReceiptNumbers(List<String> receiptNumbers) {
        this.receiptNumbers = receiptNumbers;
    }

    public String getPaid() {
        return paid;
    }
    public void setPaid(String paid) {
        this.paid = paid;
    }
}

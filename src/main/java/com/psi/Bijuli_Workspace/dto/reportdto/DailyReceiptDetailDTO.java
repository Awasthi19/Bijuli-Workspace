package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class DailyReceiptDetailDTO {

    private String receiptNumber;
    private String receiptDate;
    private BigDecimal creditAmount;
    private String entryBy;
    private String customerNo;
    private String customerNameEnglish;

    public DailyReceiptDetailDTO() {
    }

    public DailyReceiptDetailDTO(String receiptNumber, String receiptDate, BigDecimal creditAmount, String entryBy,
            String customerNo, String customerNameEnglish) {
        this.receiptNumber = receiptNumber;
        this.receiptDate = receiptDate;
        this.creditAmount = creditAmount;
        this.entryBy = entryBy;
        this.customerNo = customerNo;
        this.customerNameEnglish = customerNameEnglish;
    }

    // Getters and Setters

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getReceiptDate() {
        return receiptDate;
    }

    public void setReceiptDate(String receiptDate) {
        this.receiptDate = receiptDate;
    }

    public BigDecimal getCreditAmount() {
        return creditAmount;
    }

    public void setCreditAmount(BigDecimal creditAmount) {
        this.creditAmount = creditAmount;
    }

    public String getEntryBy() {
        return entryBy;
    }

    public void setEntryBy(String entryBy) {
        this.entryBy = entryBy;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getCustomerNameEnglish() {
        return customerNameEnglish;
    }

    public void setCustomerNameEnglish(String customerNameEnglish) {
        this.customerNameEnglish = customerNameEnglish;
    }
}

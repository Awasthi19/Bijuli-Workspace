package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.util.List;

public class PaidBillDTO {
    private String CustomerName;
    private String CustomerNo;
    private String MobileNumber;
    private String Address;
    private String receivedBy;

    private String receiptNumber;
    private String paymentDate;
    private BigDecimal totalAmount;
    private Long customerId;
    private List<ChargePaymentDTO> chargePayments;
    private BigDecimal balanceAfterPayment;
    private String type;
    private BigDecimal totalTaxableAmount;
    private BigDecimal totalVatAmount;
    private BigDecimal totalVatExemptAmount;

    // Getters and Setters
    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public List<ChargePaymentDTO> getChargePayments() {
        return chargePayments;
    }

    public void setChargePayments(List<ChargePaymentDTO> chargePayments) {
        this.chargePayments = chargePayments;
    }

    public BigDecimal getBalanceAfterPayment() {
        return balanceAfterPayment;
    }

    public void setBalanceAfterPayment(BigDecimal balanceAfterPayment) {
        this.balanceAfterPayment = balanceAfterPayment;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getTotalTaxableAmount() {
        return totalTaxableAmount;
    }

    public void setTotalTaxableAmount(BigDecimal totalTaxableAmount) {
        this.totalTaxableAmount = totalTaxableAmount;
    }

    public BigDecimal getTotalVatAmount() {
        return totalVatAmount;
    }

    public void setTotalVatAmount(BigDecimal totalVatAmount) {
        this.totalVatAmount = totalVatAmount;
    }

    public BigDecimal getTotalVatExemptAmount() {
        return totalVatExemptAmount;
    }

    public void setTotalVatExemptAmount(BigDecimal totalVatExemptAmount) {
        this.totalVatExemptAmount = totalVatExemptAmount;
    }

    public String getCustomerName() {
        return CustomerName;
    }

    public void setCustomerName(String customerName) {
        CustomerName = customerName;
    }

    public String getCustomerNo() {
        return CustomerNo;
    }

    public void setCustomerNo(String customerNo) {
        CustomerNo = customerNo;
    }

    public String getMobileNumber() {
        return MobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        MobileNumber = mobileNumber;
    }

    public String getAddress() {
        return Address;
    }

    public void setAddress(String address) {
        Address = address;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }

}

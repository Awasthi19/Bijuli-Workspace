package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class UnpaidList {
    private String customerId;
    private String customerName;
    private String PhoneNumber;
    private String Address;
    private BigDecimal DueAmount;

    // Constructor
    public UnpaidList(String customerName, BigDecimal dueAmount) {
        this.customerName = customerName;
        DueAmount = dueAmount;
    }
    // Getters and Setters
    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    public String getPhoneNumber() {
        return PhoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        PhoneNumber = phoneNumber;
    }
    public String getAddress() {
        return Address;
    }
    public void setAddress(String address) {
        Address = address;
    }
    public String getCustomerName() {
        return customerName;
    }
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    public BigDecimal getDueAmount() {
        return DueAmount;
    }
    public void setDueAmount(BigDecimal dueAmount) {
        DueAmount = dueAmount;
    }

}

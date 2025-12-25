package com.psi.Bijuli_Workspace.dto.reportdto;
import java.math.BigDecimal;

public class CustomerDueDTO {
    private String customerNumber;
    private String name;
    private String mobileNumber;
    private String address;
    private BigDecimal due;
    private BigDecimal overdueMonths;

    public CustomerDueDTO(String customerNumber, String name, String mobileNumber, String address, BigDecimal due, BigDecimal overdueMonths) {
        this.customerNumber = customerNumber;
        this.name = name;
        this.mobileNumber = mobileNumber;
        this.address = address;
        this.due = due;
        this.overdueMonths = overdueMonths;
    }

    // Getters and Setters
    public String getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(String customerNumber) { this.customerNumber = customerNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public BigDecimal getDue() { return due; }
    public void setDue(BigDecimal due) { this.due = due; }

    public BigDecimal getOverdueMonths() { return overdueMonths; }
    public void setOverdueMonths(BigDecimal overdueMonths) { this.overdueMonths = overdueMonths; }
}


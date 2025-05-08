package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class DailyReportDTO {
    private String Time;
    private String customerNo;
    private String customerName;
    private BigDecimal Tariff;
    private BigDecimal AdministrativeCharge;
    private BigDecimal PenaltyCharge;

    // Getters and Setters
    public String getTime() {
        return Time;
    }

    public void setTime(String time) {
        Time = time;
    }

    public String getCustomerNo() {
        return customerNo;
    }

    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getTariff() {
        return Tariff;
    }

    public void setTariff(BigDecimal tariff) {
        Tariff = tariff;
    }

    public BigDecimal getAdministrativeCharge() {
        return AdministrativeCharge;
    }

    public void setAdministrativeCharge(BigDecimal administrativeCharge) {
        AdministrativeCharge = administrativeCharge;
    }

    public BigDecimal getPenaltyCharge() {
        return PenaltyCharge;
    }

    public void setPenaltyCharge(BigDecimal penaltyCharge) {
        PenaltyCharge = penaltyCharge;
    }

    // Constructor matching the SQL query column order
    public DailyReportDTO(String customerId, String customerName, String paymentTime,
            BigDecimal administrativeAmount, BigDecimal penaltyAmount, BigDecimal meterReadingAmount) {
        this.customerNo = customerId;
        this.customerName = customerName;
        this.Time = paymentTime;
        this.AdministrativeCharge = administrativeAmount;
        this.PenaltyCharge = penaltyAmount;
        this.Tariff = meterReadingAmount;
    }

}

package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;
import java.sql.Date;

public class MiniReportDTO {
    private Date date;           // Matches DATE(cp.paid_date)
    private BigDecimal tariff;        // SUM of amounts for charge_type 'M'
    private BigDecimal administrativeCharge; // SUM of amounts for charge_type 'A'
    private BigDecimal penaltyCharge; // SUM of amounts for charge_type 'P'
    private BigDecimal total; // SUM of all amounts

    // Getters
    public Date getDate() {
        return date;
    }

    public BigDecimal getTariff() {
        return tariff;
    }

    public BigDecimal getAdministrativeCharge() {
        return administrativeCharge;
    }

    public BigDecimal getPenaltyCharge() {
        return penaltyCharge;
    }

    public BigDecimal getTotal() {
        return total;
    }

    // Setters
    public void setDate(Date date) {
        this.date = date;
    }

    public void setTariff(BigDecimal tariff) {
        this.tariff = tariff;
    }

    public void setAdministrativeCharge(BigDecimal administrativeCharge) {
        this.administrativeCharge = administrativeCharge;
    }

    public void setPenaltyCharge(BigDecimal penaltyCharge) {
        this.penaltyCharge = penaltyCharge;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    // Constructor
    public MiniReportDTO(Date date, BigDecimal tariff, BigDecimal administrativeCharge, BigDecimal penaltyCharge, BigDecimal total) {
        this.date = date;
        this.tariff = tariff;
        this.administrativeCharge = administrativeCharge;
        this.penaltyCharge = penaltyCharge;
        this.total = total;
    }
}
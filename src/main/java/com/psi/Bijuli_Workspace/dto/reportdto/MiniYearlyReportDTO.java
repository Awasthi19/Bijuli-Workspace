package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class MiniYearlyReportDTO {

    private BigDecimal Tariff;
    private BigDecimal AdministrativeCharge;
    private BigDecimal PenaltyCharge;

    // Getters and Setters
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

    // Constructor
    public MiniYearlyReportDTO( BigDecimal tariff, BigDecimal administrativeCharge, BigDecimal penaltyCharge) {
        Tariff = tariff;
        AdministrativeCharge = administrativeCharge;
        PenaltyCharge = penaltyCharge;
    }

    // Default Constructor
    public MiniYearlyReportDTO() {
    }
}

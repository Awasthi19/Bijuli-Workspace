package com.psi.Bijuli_Workspace.dto.reportdto;

import java.math.BigDecimal;

public class MonthlyChargeReportDTO {
    private BigDecimal tariff;
    private BigDecimal vat_collected;
    private BigDecimal administrative_charge;
    private BigDecimal penalty_charge;
    private BigDecimal total_charges;
    private BigDecimal prev_advance_payment;
    private BigDecimal total_charges_with_prev_advance;
    private BigDecimal total_credits;

    // Default constructor
    public MonthlyChargeReportDTO() {
    }

    // Parameterized constructor
    public MonthlyChargeReportDTO(BigDecimal tariff, BigDecimal administrative_charge, BigDecimal penalty_charge,
                                 BigDecimal total_charges, BigDecimal prev_advance_payment,
                                 BigDecimal total_charges_with_prev_advance, BigDecimal total_credits) {
        this.tariff = tariff;
        this.administrative_charge = administrative_charge;
        this.penalty_charge = penalty_charge;
        this.total_charges = total_charges;
        this.prev_advance_payment = prev_advance_payment;
        this.total_charges_with_prev_advance = total_charges_with_prev_advance;
        this.total_credits = total_credits;
    }

    // Getters and Setters
    public BigDecimal getTariff() {
        return tariff;
    }

    public void setTariff(BigDecimal tariff) {
        this.tariff = tariff;
    }

    public BigDecimal getVat_collected() {
        return vat_collected;
    }

    public void setVat_collected(BigDecimal vat_collected) {
        this.vat_collected = vat_collected;
    }

    public BigDecimal getAdministrative_charge() {
        return administrative_charge;
    }

    public void setAdministrative_charge(BigDecimal administrative_charge) {
        this.administrative_charge = administrative_charge;
    }

    public BigDecimal getPenalty_charge() {
        return penalty_charge;
    }

    public void setPenalty_charge(BigDecimal penalty_charge) {
        this.penalty_charge = penalty_charge;
    }

    public BigDecimal getTotal_charges() {
        return total_charges;
    }

    public void setTotal_charges(BigDecimal total_charges) {
        this.total_charges = total_charges;
    }

    public BigDecimal getPrev_advance_payment() {
        return prev_advance_payment;
    }

    public void setPrev_advance_payment(BigDecimal prev_advance_payment) {
        this.prev_advance_payment = prev_advance_payment;
    }

    public BigDecimal getTotal_charges_with_prev_advance() {
        return total_charges_with_prev_advance;
    }

    public void setTotal_charges_with_prev_advance(BigDecimal total_charges_with_prev_advance) {
        this.total_charges_with_prev_advance = total_charges_with_prev_advance;
    }

    public BigDecimal getTotal_credits() {
        return total_credits;
    }

    public void setTotal_credits(BigDecimal total_credits) {
        this.total_credits = total_credits;
    }

}


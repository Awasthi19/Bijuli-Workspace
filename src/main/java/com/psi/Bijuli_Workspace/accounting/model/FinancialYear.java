package com.psi.Bijuli_Workspace.accounting.model;

import java.time.LocalDate;

import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "financial_years")
public class FinancialYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Example: 2080
    @Column(nullable = false, unique = true)
    private Integer bsYear;

    private LocalDate startDateAd;
    private LocalDate endDateAd;

    @Enumerated(EnumType.STRING)
    private FinancialYearStatus status; // OPEN, CLOSED

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getBsYear() {
        return bsYear;
    }

    public void setBsYear(Integer bsYear) {
        this.bsYear = bsYear;
    }

    public LocalDate getStartDateAd() {
        return startDateAd;
    }

    public void setStartDateAd(LocalDate startDateAd) {
        this.startDateAd = startDateAd;
    }

    public LocalDate getEndDateAd() {
        return endDateAd;
    }

    public void setEndDateAd(LocalDate endDateAd) {
        this.endDateAd = endDateAd;
    }

    public FinancialYearStatus getStatus() {
        return status;
    }

    public void setStatus(FinancialYearStatus status) {
        this.status = status;
    }

    @Transient
    public String getFiscalYearLabel() {
        if (bsYear == null) {
            return null;
        }
        int nextYearTwoDigits = (bsYear + 1) % 100;
        return bsYear + "/" + String.format("%02d", nextYearTwoDigits);
    }

}

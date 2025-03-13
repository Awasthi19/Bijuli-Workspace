package com.psi.Bijuli_Workspace.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bsad_mapping")
public class BSADMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int bsMonth;
    private int bsYear;
    private LocalDate adMonthStart;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getBsMonth() { return bsMonth; }
    public void setBsMonth(int bsMonth) { this.bsMonth = bsMonth; }
    public int getBsYear() { return bsYear; }
    public void setBsYear(int bsYear) { this.bsYear = bsYear; }
    public LocalDate getAdMonthStart() { return adMonthStart; }
    public void setAdMonthStart(LocalDate adMonthStart) { this.adMonthStart = adMonthStart; }
}
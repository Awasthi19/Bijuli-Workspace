package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;

public class VoucherDTO {

    private Long id;
    private String voucherNo;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate voucherDate;

    private String voucherDateBs;

    private String description;
    private List<VoucherEntryDTO> entries;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private VoucherStatus status;

    private String fiscalYearLabel;

    // -------- Constructors --------

    public VoucherDTO() {
    }

    public VoucherDTO(Long id, String voucherNo, LocalDate voucherDate,
            String description, List<VoucherEntryDTO> entries,
            BigDecimal totalDebit, BigDecimal totalCredit,
            VoucherStatus status, String fiscalYearLabel) {
        this.id = id;
        this.voucherNo = voucherNo;
        this.voucherDate = voucherDate;
        this.description = description;
        this.entries = entries;
        this.totalDebit = totalDebit;
        this.totalCredit = totalCredit;
        this.status = status;
        this.fiscalYearLabel = fiscalYearLabel;
    }

    // -------- Getters & Setters --------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVoucherNo() {
        return voucherNo;
    }

    public void setVoucherNo(String voucherNo) {
        this.voucherNo = voucherNo;
    }

    public LocalDate getVoucherDate() {
        return voucherDate;
    }

    public String getVoucherDateBs() {
        return voucherDateBs;
    }

    public void setVoucherDateBs(String voucherDateBs) {
        this.voucherDateBs = voucherDateBs;
    }

    public void setVoucherDate(LocalDate voucherDate) {
        this.voucherDate = voucherDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<VoucherEntryDTO> getEntries() {
        return entries;
    }

    public void setEntries(List<VoucherEntryDTO> entries) {
        this.entries = entries;
    }

    public BigDecimal getTotalDebit() {
        return totalDebit;
    }

    public void setTotalDebit(BigDecimal totalDebit) {
        this.totalDebit = totalDebit;
    }

    public BigDecimal getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(BigDecimal totalCredit) {
        this.totalCredit = totalCredit;
    }

    public VoucherStatus getStatus() {
        return status;
    }

    public void setStatus(VoucherStatus status) {
        this.status = status;
    }

    public String getFiscalYearLabel() {
        return fiscalYearLabel;
    }

    public void setFiscalYearLabel(String fiscalYearLabel) {
        this.fiscalYearLabel = fiscalYearLabel;
    }
}

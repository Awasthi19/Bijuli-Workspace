package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class UpdateVoucherRequest {

    @NotNull(message = "Voucher date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate voucherDate;

    @NotBlank(message = "Description is required")
    private String description;

    @NotEmpty(message = "At least one entry is required")
    @Valid
    private List<VoucherEntryRequest> entries;

    // -------- Constructors --------

    public UpdateVoucherRequest() {
    }

    public UpdateVoucherRequest(LocalDate voucherDate, String description,
                                List<VoucherEntryRequest> entries) {
        this.voucherDate = voucherDate;
        this.description = description;
        this.entries = entries;
    }

    // -------- Getters & Setters --------

    public LocalDate getVoucherDate() {
        return voucherDate;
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

    public List<VoucherEntryRequest> getEntries() {
        return entries;
    }

    public void setEntries(List<VoucherEntryRequest> entries) {
        this.entries = entries;
    }
}

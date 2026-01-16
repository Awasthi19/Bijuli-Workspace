package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class CreateVoucherRequest {

    @NotBlank
    private String voucherDate; // e.g. "2081-05-15"

    @NotBlank(message = "Description is required")
    private String description;

    @NotEmpty(message = "At least one entry is required")
    @Valid
    private List<VoucherEntryRequest> entries;

    // -------- Constructors --------

    public CreateVoucherRequest() {
    }

    public CreateVoucherRequest(String voucherDate, String description,
            List<VoucherEntryRequest> entries) {
        this.voucherDate = voucherDate;
        this.description = description;
        this.entries = entries;
    }

    // -------- Getters & Setters --------

    public String getVoucherDate() {
        return voucherDate;
    }

    public void setVoucherDate(String voucherDate) {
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

package com.psi.Bijuli_Workspace.accounting.dto.voucher;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class UpdateVoucherRequest {

    @NotNull(message = "Voucher date is required")
    private String voucherDate;

    @NotBlank(message = "Description is required")
    private String description;

    @NotEmpty(message = "At least one entry is required")
    @Valid
    private List<VoucherEntryRequest> entries;

    // -------- Constructors --------

    public UpdateVoucherRequest() {
    }

    public UpdateVoucherRequest(String voucherDate, String description,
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

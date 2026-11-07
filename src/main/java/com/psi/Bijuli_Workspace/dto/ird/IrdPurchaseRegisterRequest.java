package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Full row payload for create and update. Only the four primary fields are required. */
public record IrdPurchaseRegisterRequest(
        @NotBlank(message = "date is required") String date,
        String invoiceNumber,
        String customsDeclarationNumber,
        @NotBlank(message = "supplierName is required")
        String supplierName,
        String supplierPan,
        @NotNull(message = "totalPurchaseValue is required")
        BigDecimal totalPurchaseValue,
        BigDecimal exemptPurchaseValue,
        BigDecimal taxablePurchaseValue,
        BigDecimal taxablePurchaseTax,
        BigDecimal taxableImportValue,
        BigDecimal taxableImportTax,
        BigDecimal capitalTaxablePurchaseImportValue,
        BigDecimal capitalTaxablePurchaseImportTax,
        Integer bsYear,
        Integer bsMonth) {
}

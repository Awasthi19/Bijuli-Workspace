package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Full row payload for create and update. Only the four primary fields are required. */
public record IrdPurchaseReturnRegisterRequest(
        @NotBlank(message = "date is required") String date,
        String invoiceNumber,
        String customsDeclarationNumber,
        @NotBlank(message = "supplierName is required")
        String supplierName,
        String supplierPan,
        String returnedGoodsOrServicesDescription,
        BigDecimal quantity,
        String unit,
        @NotNull(message = "totalReturnValue is required") BigDecimal totalReturnValue,
        BigDecimal exemptReturnValue,
        BigDecimal taxableReturnValue,
        BigDecimal taxableReturnTax,
        BigDecimal taxableImportReturnValue,
        BigDecimal taxableImportReturnTax,
        BigDecimal capitalTaxableReturnValue,
        BigDecimal capitalTaxableReturnTax,
        Integer bsYear,
        Integer bsMonth) {
}

package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IrdPurchaseRegisterResponse(
        Long id,
        String purchaseNumber,
        String date,
        String invoiceNumber,
        String customsDeclarationNumber,
        String supplierName,
        String supplierPan,
        BigDecimal totalPurchaseValue,
        BigDecimal exemptPurchaseValue,
        BigDecimal taxablePurchaseValue,
        BigDecimal taxablePurchaseTax,
        BigDecimal taxableImportValue,
        BigDecimal taxableImportTax,
        BigDecimal capitalTaxablePurchaseImportValue,
        BigDecimal capitalTaxablePurchaseImportTax,
        Integer bsYear,
        Integer bsMonth,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}

package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IrdPurchaseReturnRegisterResponse(
        Long id,
        String purchaseReturnNumber,
        String date,
        String invoiceNumber,
        String customsDeclarationNumber,
        String supplierName,
        String supplierPan,
        String returnedGoodsOrServicesDescription,
        BigDecimal quantity,
        String unit,
        BigDecimal totalReturnValue,
        BigDecimal exemptReturnValue,
        BigDecimal taxableReturnValue,
        BigDecimal taxableReturnTax,
        BigDecimal taxableImportReturnValue,
        BigDecimal taxableImportReturnTax,
        BigDecimal capitalTaxableReturnValue,
        BigDecimal capitalTaxableReturnTax,
        Integer bsYear,
        Integer bsMonth,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}

package com.psi.Bijuli_Workspace.dto.ird;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record IrdSalesReturnRowDTO(
        String date,
        String invoiceNumber,
        String creditNoteNumber,
        String buyerName,
        String buyerPan,
        String goodsOrServicesName,
        Integer quantity,
        String unit,
        BigDecimal price,
        BigDecimal tax,
        BigDecimal totalReturn,
        BigDecimal localTaxExemptReturnValue,
        BigDecimal taxableReturn,
        BigDecimal totalInvoiceAmount,
        int bsYear,
        int bsMonth,
        boolean synced,
        LocalDateTime syncDate) {
}

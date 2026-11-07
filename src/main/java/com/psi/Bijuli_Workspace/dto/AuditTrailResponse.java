package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;

public record AuditTrailResponse(
        String dateBs,
        String action,
        String userId,
        String documentNumber,
        BigDecimal amount,
        String customerName,
        String customerPan,
        String customerNo) {
}

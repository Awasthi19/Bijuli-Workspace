package com.psi.Bijuli_Workspace.dto;

import java.util.List;

public record AuditTrailFilterOptions(
        List<String> actions,
        List<String> entityTypes,
        List<String> userIds,
        List<String> invoiceNumbers,
        List<Boolean> successValues) {
}

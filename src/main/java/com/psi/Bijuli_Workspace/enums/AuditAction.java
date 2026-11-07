package com.psi.Bijuli_Workspace.enums;

import java.util.Arrays;

/** The complete allow-list of actions that may be written to audit_trail. */
public enum AuditAction {
    INVOICE_ISSUED,
    INVOICE_CANCELLED,
    INVOICE_PRINTED,
    CREDIT_NOTE_CREATED,
    PURCHASE_CREATED,
    PURCHASE_DELETED,
    PURCHASE_RETURNED;

    public static AuditAction require(String value) {
        return Arrays.stream(values())
                .filter(action -> action.name().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported audit action: " + value));
    }
}

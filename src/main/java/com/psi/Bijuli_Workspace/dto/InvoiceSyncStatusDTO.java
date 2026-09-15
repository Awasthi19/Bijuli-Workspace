package com.psi.Bijuli_Workspace.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceSyncStatusDTO(String invoiceNumber, LocalDate invoiceDate, String customer,
        BigDecimal taxableAmount, BigDecimal vat, BigDecimal total, boolean synced,
        boolean exported, LocalDateTime lastAttempt, String status, String cbmsCode, String message) { }

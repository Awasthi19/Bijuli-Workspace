package com.psi.Bijuli_Workspace.dto;

public record CbmsSyncResult(String invoiceNumber, boolean synced, String status,
        String cbmsCode, String message) { }

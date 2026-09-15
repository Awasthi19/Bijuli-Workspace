package com.psi.Bijuli_Workspace.dto;

import java.time.LocalDate;

public record CreditNoteRequest(String invoiceNumber, LocalDate creditNoteDate, String reason) { }

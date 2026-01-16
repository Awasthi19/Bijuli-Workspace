package com.psi.Bijuli_Workspace.accounting.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.ledger.LedgerDTO;
import com.psi.Bijuli_Workspace.accounting.service.LedgerService;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<LedgerDTO> getLedger(
            @PathVariable Long accountId,
            @RequestParam Long financialYearId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        LedgerDTO ledger;

        if (startDate != null && endDate != null) {
            ledger = ledgerService.getLedgerByDateRange(accountId, startDate, endDate);
        } else {
            ledger = ledgerService.getLedger(accountId, financialYearId);
        }

        return ResponseEntity.ok(ledger);
    }
}

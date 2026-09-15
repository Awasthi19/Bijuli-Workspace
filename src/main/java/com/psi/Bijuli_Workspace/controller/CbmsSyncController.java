package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.service.CreditNoteService;
import com.psi.Bijuli_Workspace.dto.InvoiceSyncStatusDTO;
import com.psi.Bijuli_Workspace.service.CbmsSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cbms")
public class CbmsSyncController {
    private final CbmsSyncService service;
    private final CreditNoteService creditNoteService;
    public CbmsSyncController(CbmsSyncService service, CreditNoteService creditNoteService) {
        this.service = service;
        this.creditNoteService = creditNoteService;
    }

    @GetMapping("/invoices/status")
    public List<InvoiceSyncStatusDTO> statuses(@RequestParam(required = false) Boolean synced,
            @RequestParam(required = false) Boolean exported,
            @RequestParam(required = false) String status) {
        return service.statuses(synced, exported, status);
    }

    @PostMapping("/invoices/{invoiceNumber}/sync")
    public ResponseEntity<CbmsSyncResult> sync(@PathVariable String invoiceNumber, Authentication authentication) {
        return ResponseEntity.ok(service.syncInvoice(invoiceNumber, user(authentication)));
    }

    @PostMapping("/invoices/sync")
    public ResponseEntity<List<CbmsSyncResult>> syncInvoices(Authentication authentication) {
        return ResponseEntity.ok(service.syncAllInvoices(user(authentication)));
    }

    @PostMapping("/credit-notes/sync")
    public ResponseEntity<List<CbmsSyncResult>> syncCreditNotes(Authentication authentication) {
        return ResponseEntity.ok(service.syncAllCreditNotes(user(authentication)));
    }

    @PostMapping("/credit-notes/{creditNoteNumber}/sync")
    public ResponseEntity<CbmsSyncResult> syncCreditNote(@PathVariable String creditNoteNumber,
            Authentication authentication) {
        return ResponseEntity.ok(creditNoteService.sync(creditNoteNumber, user(authentication)));
    }

    @PostMapping("/sync")
    public ResponseEntity<List<CbmsSyncResult>> syncAll(Authentication authentication) {
        return ResponseEntity.ok(service.syncAll(user(authentication)));
    }

    private String user(Authentication authentication) { return authentication == null ? "system" : authentication.getName(); }
}

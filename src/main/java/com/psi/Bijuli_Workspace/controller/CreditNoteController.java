package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.service.CreditNoteService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/credit-notes")
public class CreditNoteController {
    private final CreditNoteService service;
    public CreditNoteController(CreditNoteService service) { this.service = service; }

    @GetMapping
    public List<CreditNoteResponse> list() { return service.list(); }

    @GetMapping("/report")
    public Page<CreditNoteResponse> report(@RequestParam(required = false) String invoiceNumber,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(size = 50) Pageable pageable) {
        return service.report(invoiceNumber, startDate, endDate, pageable);
    }
}

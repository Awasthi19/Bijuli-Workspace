package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.AuditTrailFilterOptions;
import com.psi.Bijuli_Workspace.model.AuditTrail;
import com.psi.Bijuli_Workspace.service.AuditTrailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/audit-trail")
public class AuditTrailController {
    private final AuditTrailService service;

    public AuditTrailController(AuditTrailService service) { this.service = service; }

    @GetMapping("/filters")
    public AuditTrailFilterOptions filterOptions() {
        return service.filterOptions();
    }

    @GetMapping
    public Page<AuditTrail> search(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Boolean success,
            @RequestParam(required = false) String invoiceNumber,
            @PageableDefault(size = 50) Pageable pageable) {
        return service.search(from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay(), userId, action,
                entityType, success, invoiceNumber, pageable);
    }
}

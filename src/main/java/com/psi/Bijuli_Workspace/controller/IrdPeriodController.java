package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.ird.IrdExportResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPeriodListDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdPeriodReportDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdSubmissionResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdSyncJobAcceptedResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdSyncJobStatusResponse;
import com.psi.Bijuli_Workspace.service.IrdSyncJobService;
import com.psi.Bijuli_Workspace.service.IrdPeriodService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ird")
public class IrdPeriodController {
    private final IrdPeriodService service;
    private final IrdSyncJobService syncJobService;

    public IrdPeriodController(IrdPeriodService service, IrdSyncJobService syncJobService) {
        this.service = service;
        this.syncJobService = syncJobService;
    }

    @GetMapping("/periods")
    public List<IrdPeriodListDTO> periods(@RequestParam String fiscalYear) {
        return service.listPeriods(fiscalYear);
    }

    @GetMapping("/periods/{bsYear}/{bsMonth}")
    public IrdPeriodReportDTO period(@PathVariable int bsYear, @PathVariable int bsMonth) {
        return service.report(bsYear, bsMonth);
    }

    @PostMapping("/periods/{bsYear}/{bsMonth}/submit")
    public IrdSubmissionResponse submit(@PathVariable int bsYear, @PathVariable int bsMonth,
            Authentication authentication) {
        return service.sync(bsYear, bsMonth, user(authentication), IrdPeriodService.SyncScope.BOTH);
    }

    @PostMapping("/periods/{bsYear}/{bsMonth}/sync")
    public ResponseEntity<IrdSyncJobAcceptedResponse> sync(@PathVariable int bsYear, @PathVariable int bsMonth,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(syncJobService.start(bsYear, bsMonth, IrdPeriodService.SyncScope.BOTH, user(authentication)));
    }

    @PostMapping("/periods/{bsYear}/{bsMonth}/sync/invoices")
    public ResponseEntity<IrdSyncJobAcceptedResponse> syncInvoices(@PathVariable int bsYear, @PathVariable int bsMonth,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(syncJobService.start(bsYear, bsMonth, IrdPeriodService.SyncScope.INVOICES, user(authentication)));
    }

    @PostMapping("/periods/{bsYear}/{bsMonth}/sync/credit-notes")
    public ResponseEntity<IrdSyncJobAcceptedResponse> syncCreditNotes(@PathVariable int bsYear, @PathVariable int bsMonth,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(syncJobService.start(bsYear, bsMonth, IrdPeriodService.SyncScope.CREDIT_NOTES, user(authentication)));
    }

    @GetMapping("/sync-jobs/{jobId}")
    public IrdSyncJobStatusResponse syncJobStatus(@PathVariable String jobId) {
        return syncJobService.status(jobId);
    }

    @PostMapping("/periods/{bsYear}/{bsMonth}/export")
    public IrdExportResponse export(@PathVariable int bsYear, @PathVariable int bsMonth,
            Authentication authentication) {
        return service.markExported(bsYear, bsMonth, user(authentication));
    }

    @GetMapping("/periods/{bsYear}/{bsMonth}/export/download")
    public IrdExportResponse download(@PathVariable int bsYear, @PathVariable int bsMonth) {
        return service.download(bsYear, bsMonth);
    }

    private String user(Authentication authentication) {
        return authentication == null ? "system" : authentication.getName();
    }
}

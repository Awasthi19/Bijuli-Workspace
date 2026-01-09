package com.psi.Bijuli_Workspace.accounting.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.report.AccountTypeReportDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.service.AccountTypeReportService;

@RestController
@RequestMapping("/api/accounting/reports")
public class AccountTypeReportController {

    @Autowired
    private AccountTypeReportService reportService;

    @GetMapping("/account-type")
    public ResponseEntity<AccountTypeReportDTO> getAccountTypeReport(
            @RequestParam AccountType accountType,
            @RequestParam Long financialYearId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        AccountTypeReportDTO report = reportService.generateAccountTypeReport(
                accountType, financialYearId, startDate, endDate);
        
        return ResponseEntity.ok(report);
    }
}
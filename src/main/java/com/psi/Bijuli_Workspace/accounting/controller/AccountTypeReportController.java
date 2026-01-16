package com.psi.Bijuli_Workspace.accounting.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.report.AccountTypeReportDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.service.AccountTypeReportService;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;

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

    /**
     * Generate account type report
     * 
     * @param type            - Account type (ASSET, LIABILITY, INCOME, EXPENSE)
     * @param financialYearId - Financial year ID (required)
     * @param startDate       - Optional start date (defaults to financial year
     *                        start)
     * @param endDate         - Optional end date (defaults to financial year end)
     * @return Account type report with all accounts and their voucher entries
     */
    @GetMapping("/{type}")
    public ResponseEntity<ApiResponse<AccountTypeReportDTO>> getAccountTypeReport(
            @PathVariable String type,
            @RequestParam Long financialYearId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        // Parse account type
        AccountType accountType;
        try {
            accountType = AccountType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false,
                            "Invalid account type. Valid types: ASSET, LIABILITY, INCOME, EXPENSE",
                            null));
        }

        AccountTypeReportDTO report = reportService.generateAccountTypeReport(
                accountType, financialYearId, startDate, endDate);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Report generated successfully", report));
    }
}
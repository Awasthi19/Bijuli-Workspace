package com.psi.Bijuli_Workspace.accounting.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.report.FinalReportDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.service.FinalReportService;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;

@RestController
@RequestMapping("/api/reports/account-type")
public class FinalReportController {

    private final FinalReportService reportService;

    public FinalReportController(FinalReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Generate comprehensive account type report
     * 
     * Endpoint: GET /api/reports/account-type/{type}
     * 
     * @param type - Account type (ASSET, LIABILITY, INCOME, EXPENSE) - case insensitive
     * @param financialYearId - Financial year ID (required)
     * @param startDateBs - Optional start date in BS format (YYYY-MM-DD)
     * @param endDateBs - Optional end date in BS format (YYYY-MM-DD)
     * 
     * @return Detailed report containing:
     *         - All accounts of the specified type (including empty accounts)
     *         - Opening and closing balances
     *         - All voucher entries with both BS and AD dates
     *         - Running balance for each transaction
     *         - Account hierarchy information
     *         - Transaction statistics
     * 
     * Examples:
     * GET /api/reports/account-type/ASSET?financialYearId=1
     * GET /api/reports/account-type/EXPENSE?financialYearId=1&startDateBs=2080-01-01&endDateBs=2080-12-30
     */
    @GetMapping("/{type}")
    public ResponseEntity<ApiResponse<FinalReportDTO>> getAccountTypeReport(
            @PathVariable String type,
            @RequestParam Long financialYearId,
            @RequestParam(required = false) String startDateBs,
            @RequestParam(required = false) String endDateBs) {

        // Parse and validate account type
        AccountType accountType;
        try {
            accountType = AccountType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, 
                            "Invalid account type '" + type + "'. Valid types: ASSET, LIABILITY, INCOME, EXPENSE", 
                            null));
        }

        // Validate date format if provided
        if (startDateBs != null && !isValidBsDate(startDateBs)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, 
                            "Invalid startDateBs format. Use YYYY-MM-DD (e.g., 2080-01-01)", 
                            null));
        }
        
        if (endDateBs != null && !isValidBsDate(endDateBs)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, 
                            "Invalid endDateBs format. Use YYYY-MM-DD (e.g., 2080-12-30)", 
                            null));
        }

        FinalReportDTO report = reportService.generateFinalReport(
                accountType, financialYearId, startDateBs, endDateBs);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account type report generated successfully", report));
    }

    /**
     * Validate BS date format (YYYY-MM-DD)
     */
    private boolean isValidBsDate(String date) {
        if (date == null || date.isEmpty()) {
            return false;
        }
        // Basic format check: YYYY-MM-DD
        return date.matches("^\\d{4}-\\d{2}-\\d{2}$");
    }
}
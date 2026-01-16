package com.psi.Bijuli_Workspace.accounting.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.account.CreateFinancialYearRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.FinancialYearResponse;
import com.psi.Bijuli_Workspace.accounting.dto.report.FinancialYearUpdateRequest;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.service.FinancialYearService;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;

@RestController
@RequestMapping("/api/financial-years")
public class FinancialYearController {

    private final FinancialYearService financialYearService;

    public FinancialYearController(FinancialYearService financialYearService) {
        this.financialYearService = financialYearService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FinancialYear>> create(
            @RequestBody CreateFinancialYearRequest request) {

        FinancialYear saved = financialYearService.createYear(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Financial year created", saved));
    }

    @PutMapping("/{id}/open")
    public ResponseEntity<ApiResponse<Void>> openYear(@PathVariable Long id) {
        financialYearService.openYear(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Financial year opened successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FinancialYearResponse>>> getAll() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Financial years fetched",
                        financialYearService.getAll()));
    }

    @GetMapping("/open")
    public ResponseEntity<ApiResponse<FinancialYear>> getOpenYear() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Open financial year fetched",
                        financialYearService.getOpenYear()));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<ApiResponse<Void>> closeYear(@PathVariable Long id) {
        financialYearService.closeYear(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Financial year closed successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FinancialYear>> updateYear(
            @PathVariable Long id,
            @RequestBody FinancialYearUpdateRequest request) {

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Financial year updated",
                        financialYearService.updateYear(id, request)));
    }
}

package com.psi.Bijuli_Workspace.accounting.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.service.FinancialYearService;

@RestController
@RequestMapping("/api/financial-years")
public class FinancialYearController {

    private final FinancialYearService financialYearService;

    public FinancialYearController(FinancialYearService financialYearService) {
        this.financialYearService = financialYearService;
    }

    @PostMapping
    public ResponseEntity<FinancialYear> create(@RequestBody FinancialYear year) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(financialYearService.createYear(year));
    }

    @GetMapping
    public ResponseEntity<List<FinancialYear>> getAll() {
        return ResponseEntity.ok(financialYearService.getAll());
    }

    @GetMapping("/open")
    public ResponseEntity<FinancialYear> getOpenYear() {
        return ResponseEntity.ok(financialYearService.getOpenYear());
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<Void> closeYear(@PathVariable Long id) {
        financialYearService.closeYear(id);
        return ResponseEntity.noContent().build();
    }
}

package com.psi.Bijuli_Workspace.accounting.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountOpeningBalanceDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateOpeningBalanceRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.UpdateOpeningBalanceRequest;
import com.psi.Bijuli_Workspace.accounting.service.AccountOpeningBalanceService;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/opening-balances")
public class AccountOpeningBalanceController {

    private final AccountOpeningBalanceService service;

    public AccountOpeningBalanceController(AccountOpeningBalanceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountOpeningBalanceDTO>> create(
            @Valid @RequestBody CreateOpeningBalanceRequest request) {

        AccountOpeningBalanceDTO created = service.createOpeningBalance(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Opening balance created successfully", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountOpeningBalanceDTO>>> getAll(
            @RequestParam(required = false) Long financialYearId) {

        List<AccountOpeningBalanceDTO> balances;

        if (financialYearId != null) {
            balances = service.getByFinancialYearId(financialYearId);
        } else {
            balances = service.getAll();
        }

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Opening balances fetched successfully", balances));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountOpeningBalanceDTO>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOpeningBalanceRequest request) {

        AccountOpeningBalanceDTO updated = service.updateOpeningBalance(id, request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Opening balance updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.deleteOpeningBalance(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Opening balance deleted successfully"));
    }
}
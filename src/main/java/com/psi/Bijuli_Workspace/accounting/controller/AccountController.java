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

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.UpdateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.ledger.AccountSummaryDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.service.AccountService;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getAllAccounts(
            @RequestParam Long financialYearId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) AccountType type,
            @RequestParam(required = false) String search) {

        List<AccountDTO> accounts;

        if (search != null && !search.isEmpty()) {
            accounts = accountService.searchAccounts(search, type, financialYearId);
        } else if (active != null && active) {
            accounts = accountService.getActiveAccounts(financialYearId);
        } else if (type != null) {
            accounts = accountService.getAccountsByType(type, financialYearId);
        } else {
            accounts = accountService.getAllAccounts(financialYearId);
        }

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Accounts fetched successfully", accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountById(@PathVariable Long id) {
        AccountDTO account = accountService.getAccountById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account fetched successfully", account));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountByCode(@PathVariable String code) {
        AccountDTO account = accountService.getAccountByCode(code);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account fetched successfully", account));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<AccountSummaryDTO>> getAccountSummary(
            @RequestParam Long financialYearId) {

        AccountSummaryDTO summary = accountService.getAccountSummary(financialYearId);

        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account summary fetched successfully", summary));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountDTO>> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {

        AccountDTO account = accountService.createAccount(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Account created successfully", account));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountDTO>> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountRequest request) {

        AccountDTO account = accountService.updateAccount(id, request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account updated successfully", account));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Account deleted successfully"));
    }
}
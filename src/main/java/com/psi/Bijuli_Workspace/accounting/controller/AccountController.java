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

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) AccountType type,
            @RequestParam(required = false) String search) {

        List<AccountDTO> accounts;

        if (search != null && !search.isEmpty()) {
            accounts = accountService.searchAccounts(search, type);
        } else if (active != null && active) {
            accounts = accountService.getActiveAccounts();
        } else if (type != null) {
            accounts = accountService.getAccountsByType(type);
        } else {
            accounts = accountService.getAllAccounts();
        }

        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable Long id) {
        AccountDTO account = accountService.getAccountById(id);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<AccountDTO> getAccountByCode(@PathVariable String code) {
        AccountDTO account = accountService.getAccountByCode(code);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/summary")
    public ResponseEntity<AccountSummaryDTO> getAccountSummary() {
        AccountSummaryDTO summary = accountService.getAccountSummary();
        return ResponseEntity.ok(summary);
    }

    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {

        AccountDTO account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountDTO> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountRequest request) {

        AccountDTO account = accountService.updateAccount(id, request);
        return ResponseEntity.ok(account);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}

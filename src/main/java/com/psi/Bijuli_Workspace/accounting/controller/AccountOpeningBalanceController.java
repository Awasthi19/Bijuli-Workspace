package com.psi.Bijuli_Workspace.accounting.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountOpeningBalanceDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateOpeningBalanceRequest;
import com.psi.Bijuli_Workspace.accounting.service.AccountOpeningBalanceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/opening-balances")
public class AccountOpeningBalanceController {

    private final AccountOpeningBalanceService service;

    public AccountOpeningBalanceController(AccountOpeningBalanceService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AccountOpeningBalanceDTO> create(
            @Valid @RequestBody CreateOpeningBalanceRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.createOpeningBalance(request));
    }

    @GetMapping
    public ResponseEntity<List<AccountOpeningBalanceDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

}

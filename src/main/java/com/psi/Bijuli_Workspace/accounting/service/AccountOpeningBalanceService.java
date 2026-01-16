package com.psi.Bijuli_Workspace.accounting.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountOpeningBalanceDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateOpeningBalanceRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.UpdateOpeningBalanceRequest;
import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.repository.AccountOpeningBalanceRepository;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;

@Service
public class AccountOpeningBalanceService {

    private final AccountOpeningBalanceRepository repository;
    private final AccountRepository accountRepository;
    private final FinancialYearRepository financialYearRepository;

    public AccountOpeningBalanceService(
            AccountOpeningBalanceRepository repository,
            AccountRepository accountRepository,
            FinancialYearRepository financialYearRepository) {

        this.repository = repository;
        this.accountRepository = accountRepository;
        this.financialYearRepository = financialYearRepository;
    }

    @Transactional
    public AccountOpeningBalanceDTO createOpeningBalance(
            CreateOpeningBalanceRequest request) {

        if (repository.existsByAccountIdAndFinancialYearId(
                request.getAccountId(), request.getFinancialYearId())) {
            throw new RuntimeException(
                    "Opening balance already exists for this account and year");
        }

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        FinancialYear year = financialYearRepository.findById(
                request.getFinancialYearId())
                .orElseThrow(() -> new RuntimeException("Financial year not found"));

        if (year.getStatus() == FinancialYearStatus.CLOSED) {
            throw new IllegalStateException(
                    "Cannot modify opening balance for a closed financial year");
        }

        AccountOpeningBalance ob = new AccountOpeningBalance();
        ob.setAccount(account);
        ob.setFinancialYear(year);
        ob.setOpeningBalance(request.getOpeningBalance());

        AccountOpeningBalance saved = repository.save(ob);

        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<AccountOpeningBalanceDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccountOpeningBalanceDTO> getByFinancialYearId(Long yearId) {
        if (!financialYearRepository.existsById(yearId)) {
            throw new RuntimeException("Financial year not found");
        }

        return repository.findByFinancialYearId(yearId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public AccountOpeningBalanceDTO updateOpeningBalance(
            Long id, UpdateOpeningBalanceRequest request) {

        AccountOpeningBalance ob = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Opening balance not found"));

        FinancialYear year = ob.getFinancialYear();
        if (year.getStatus() == FinancialYearStatus.CLOSED) {
            throw new IllegalStateException(
                    "Cannot modify opening balance for a closed financial year");
        }

        ob.setOpeningBalance(request.getOpeningBalance());

        AccountOpeningBalance saved = repository.save(ob);

        return toDTO(saved);
    }

    @Transactional
    public void deleteOpeningBalance(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Opening balance not found");
        }
        repository.deleteById(id);
    }

    private AccountOpeningBalanceDTO toDTO(AccountOpeningBalance ob) {
        AccountOpeningBalanceDTO dto = new AccountOpeningBalanceDTO();
        dto.setId(ob.getId());
        dto.setAccountId(ob.getAccount().getId());
        dto.setAccountName(ob.getAccount().getName());
        dto.setFinancialYearId(ob.getFinancialYear().getId());
        dto.setBsYear(ob.getFinancialYear().getBsYear());
        dto.setOpeningBalance(ob.getOpeningBalance());

        dto.setFiscalYearLabel(
                ob.getFinancialYear().getFiscalYearLabel());
        return dto;
    }
}
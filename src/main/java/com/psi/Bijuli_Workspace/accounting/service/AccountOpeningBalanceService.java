package com.psi.Bijuli_Workspace.accounting.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountOpeningBalanceDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateOpeningBalanceRequest;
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

        AccountOpeningBalance ob = new AccountOpeningBalance();
        ob.setAccount(account);
        ob.setFinancialYear(year);
        ob.setOpeningBalance(request.getOpeningBalance());

        AccountOpeningBalance saved = repository.save(ob);

        AccountOpeningBalanceDTO dto = new AccountOpeningBalanceDTO();
        dto.setId(saved.getId());
        dto.setAccountId(account.getId());
        dto.setAccountName(account.getName());
        dto.setFinancialYearId(year.getId());
        dto.setBsYear(year.getBsYear());
        dto.setOpeningBalance(saved.getOpeningBalance());

        return dto;
    }

    @Transactional(readOnly = true)
    public List<AccountOpeningBalanceDTO> getAll() {

        return repository.findAll()
                .stream()
                .map(ob -> {
                    AccountOpeningBalanceDTO dto = new AccountOpeningBalanceDTO();
                    dto.setId(ob.getId());
                    dto.setAccountId(ob.getAccount().getId());
                    dto.setAccountName(ob.getAccount().getName());
                    dto.setFinancialYearId(ob.getFinancialYear().getId());
                    dto.setBsYear(ob.getFinancialYear().getBsYear());
                    dto.setOpeningBalance(ob.getOpeningBalance());
                    return dto;
                })
                .toList();
    }

}

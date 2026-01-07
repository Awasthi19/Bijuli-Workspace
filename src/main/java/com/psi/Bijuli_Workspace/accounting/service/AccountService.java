package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.UpdateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.ledger.AccountSummaryDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getActiveAccounts() {
        return accountRepository.findByActiveTrue()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAccountsByType(AccountType type) {
        return accountRepository.findByType(type)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        return mapToDTO(account);
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountByCode(String code) {
        Account account = accountRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Account not found with code: " + code));
        return mapToDTO(account);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> searchAccounts(String search, AccountType type) {
        List<Account> accounts;

        if (type != null) {
            accounts = accountRepository.searchAccountsByType(type, search);
        } else {
            accounts = accountRepository.searchAccounts(search);
        }

        return accounts.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountDTO createAccount(CreateAccountRequest request) {

        if (accountRepository.existsByCode(request.getCode())) {
            throw new RuntimeException(
                    "Account with code " + request.getCode() + " already exists");
        }

        Account account = new Account();
        account.setCode(request.getCode());
        account.setName(request.getName());
        account.setType(request.getType());
        account.setFormNo(request.getFormNo());
        account.setBalance(
                request.getInitialBalance() != null
                        ? request.getInitialBalance()
                        : BigDecimal.ZERO
        );
        account.setActive(true);

        account = accountRepository.save(account);
        return mapToDTO(account);
    }

    @Transactional
    public AccountDTO updateAccount(Long id, UpdateAccountRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        account.setName(request.getName());

        if (request.getActive() != null) {
            account.setActive(request.getActive());
        }

        account = accountRepository.save(account);
        return mapToDTO(account);
    }

    @Transactional
    public void deleteAccount(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new RuntimeException("Account not found with id: " + id);
        }
        accountRepository.deleteById(id);
    }

    @Transactional
    public void updateAccountBalance(Long accountId, BigDecimal amount) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public AccountSummaryDTO getAccountSummary() {

        List<Account> accounts = accountRepository.findAll();

        BigDecimal assetTotal = accounts.stream()
                .filter(a -> a.getType() == AccountType.ASSET)
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal liabilityTotal = accounts.stream()
                .filter(a -> a.getType() == AccountType.LIABILITY)
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal incomeTotal = accounts.stream()
                .filter(a -> a.getType() == AccountType.INCOME)
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenseTotal = accounts.stream()
                .filter(a -> a.getType() == AccountType.EXPENSE)
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        AccountSummaryDTO summaryDTO = new AccountSummaryDTO();
        summaryDTO.setAssetTotal(assetTotal);
        summaryDTO.setLiabilityTotal(liabilityTotal);
        summaryDTO.setIncomeTotal(incomeTotal);
        summaryDTO.setExpenseTotal(expenseTotal);
        summaryDTO.setTotalAccounts(accounts.size());

        return summaryDTO;
    }

    private AccountDTO mapToDTO(Account account) {

        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setCode(account.getCode());
        dto.setName(account.getName());
        dto.setType(account.getType());
        dto.setFormNo(account.getFormNo());
        dto.setBalance(account.getBalance());
        dto.setActive(account.getActive());

        return dto;
    }
}

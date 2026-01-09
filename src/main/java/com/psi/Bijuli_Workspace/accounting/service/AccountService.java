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
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.AccountOpeningBalanceRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountOpeningBalanceRepository openingBalanceRepository;
    private final FinancialYearRepository financialYearRepository;

    public AccountService(AccountRepository accountRepository,
                         AccountOpeningBalanceRepository openingBalanceRepository,
                         FinancialYearRepository financialYearRepository) {
        this.accountRepository = accountRepository;
        this.openingBalanceRepository = openingBalanceRepository;
        this.financialYearRepository = financialYearRepository;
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
        account.setActive(true);

        // Handle parent account if provided
        if (request.getParentAccountId() != null) {
            Account parentAccount = accountRepository.findById(request.getParentAccountId())
                    .orElseThrow(() -> new RuntimeException(
                            "Parent account not found with id: " + request.getParentAccountId()));
            account.setParentAccount(parentAccount);
        }

        account = accountRepository.save(account);

        // Set initial opening balance if provided
        if (request.getInitialBalance() != null && 
            request.getInitialBalance().compareTo(BigDecimal.ZERO) != 0) {
            
            FinancialYear currentYear = financialYearRepository.findCurrentFinancialYear()
                    .orElseThrow(() -> new RuntimeException("No active financial year found"));
            
            AccountOpeningBalance openingBalance = new AccountOpeningBalance();
            openingBalance.setAccount(account);
            openingBalance.setFinancialYear(currentYear);
            openingBalance.setOpeningBalance(request.getInitialBalance());
            openingBalanceRepository.save(openingBalance);
        }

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

        // Handle parent account update if provided
        if (request.getParentAccountId() != null) {
            if (request.getParentAccountId().equals(id)) {
                throw new RuntimeException("Account cannot be its own parent");
            }
            
            Account parentAccount = accountRepository.findById(request.getParentAccountId())
                    .orElseThrow(() -> new RuntimeException(
                            "Parent account not found with id: " + request.getParentAccountId()));
            
            // Check for circular reference
            if (isCircularReference(account, parentAccount)) {
                throw new RuntimeException("Cannot set parent account - would create circular reference");
            }
            
            account.setParentAccount(parentAccount);
        }

        account = accountRepository.save(account);
        return mapToDTO(account);
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        
        // Check if account has sub-accounts
        if (!account.getSubAccounts().isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete account with sub-accounts. Delete sub-accounts first.");
        }
        
        // Check if account has transactions (you'll need to implement this check)
        // if (hasTransactions(id)) {
        //     throw new RuntimeException("Cannot delete account with existing transactions");
        // }
        
        accountRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public AccountSummaryDTO getAccountSummary() {
        
        FinancialYear currentYear = financialYearRepository.findCurrentFinancialYear()
                .orElseThrow(() -> new RuntimeException("No active financial year found"));

        List<Account> accounts = accountRepository.findAll();

        // Calculate balances based on opening balances and transactions
        BigDecimal assetTotal = calculateTotalByType(accounts, AccountType.ASSET, currentYear);
        BigDecimal liabilityTotal = calculateTotalByType(accounts, AccountType.LIABILITY, currentYear);
        BigDecimal incomeTotal = calculateTotalByType(accounts, AccountType.INCOME, currentYear);
        BigDecimal expenseTotal = calculateTotalByType(accounts, AccountType.EXPENSE, currentYear);

        AccountSummaryDTO summaryDTO = new AccountSummaryDTO();
        summaryDTO.setAssetTotal(assetTotal);
        summaryDTO.setLiabilityTotal(liabilityTotal);
        summaryDTO.setIncomeTotal(incomeTotal);
        summaryDTO.setExpenseTotal(expenseTotal);
        summaryDTO.setTotalAccounts(accounts.size());

        return summaryDTO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId, FinancialYear financialYear) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        
        // Get opening balance for the financial year
        BigDecimal openingBalance = openingBalanceRepository
                .findByAccountAndFinancialYear(account, financialYear)
                .map(AccountOpeningBalance::getOpeningBalance)
                .orElse(BigDecimal.ZERO);
        
        // Add transaction totals (you'll need to implement this)
        // BigDecimal transactionBalance = calculateTransactionBalance(accountId, financialYear);
        
        return openingBalance; // + transactionBalance
    }

    @Transactional
    public void setOpeningBalance(Long accountId, Long financialYearId, BigDecimal balance) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        
        FinancialYear financialYear = financialYearRepository.findById(financialYearId)
                .orElseThrow(() -> new RuntimeException("Financial year not found with id: " + financialYearId));
        
        AccountOpeningBalance openingBalance = openingBalanceRepository
                .findByAccountAndFinancialYear(account, financialYear)
                .orElse(new AccountOpeningBalance());
        
        openingBalance.setAccount(account);
        openingBalance.setFinancialYear(financialYear);
        openingBalance.setOpeningBalance(balance);
        
        openingBalanceRepository.save(openingBalance);
    }

    public boolean isLeafAccount(Account account) {
        return account.getSubAccounts() == null || account.getSubAccounts().isEmpty();
    }

    public void validateAccountIsLeaf(Account account) {
        if (!isLeafAccount(account)) {
            throw new RuntimeException(
                    "Vouchers can only be posted to leaf accounts (accounts without sub-accounts): " 
                    + account.getName());
        }
    }

    private boolean isCircularReference(Account account, Account potentialParent) {
        Account current = potentialParent;
        while (current != null) {
            if (current.getId().equals(account.getId())) {
                return true;
            }
            current = current.getParentAccount();
        }
        return false;
    }

    private BigDecimal calculateTotalByType(List<Account> accounts, AccountType type, 
                                           FinancialYear financialYear) {
        return accounts.stream()
                .filter(a -> a.getType() == type)
                .map(a -> getAccountBalance(a.getId(), financialYear))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private AccountDTO mapToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setCode(account.getCode());
        dto.setName(account.getName());
        dto.setType(account.getType());
        dto.setFormNo(account.getFormNo());
        dto.setActive(account.getActive());
        
        if (account.getParentAccount() != null) {
            dto.setParentAccountId(account.getParentAccount().getId());
            dto.setParentAccountName(account.getParentAccount().getName());
        }
        
        dto.setHasSubAccounts(!isLeafAccount(account));
        
        return dto;
    }
}
package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountDTO;
import com.psi.Bijuli_Workspace.accounting.dto.account.CreateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.account.DebitCreditSum;
import com.psi.Bijuli_Workspace.accounting.dto.account.UpdateAccountRequest;
import com.psi.Bijuli_Workspace.accounting.dto.ledger.AccountSummaryDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.repository.AccountOpeningBalanceRepository;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;
import com.psi.Bijuli_Workspace.accounting.repository.VoucherEntryRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountOpeningBalanceRepository openingBalanceRepository;
    private final FinancialYearRepository financialYearRepository;
    private final VoucherEntryRepository voucherEntryRepository;

    public AccountService(AccountRepository accountRepository,
            AccountOpeningBalanceRepository openingBalanceRepository,
            FinancialYearRepository financialYearRepository,
            VoucherEntryRepository voucherEntryRepository) {
        this.accountRepository = accountRepository;
        this.openingBalanceRepository = openingBalanceRepository;
        this.financialYearRepository = financialYearRepository;
        this.voucherEntryRepository = voucherEntryRepository;
    }

    // =========================
    // GET ALL ACCOUNTS
    // =========================

    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return getAllAccounts(null);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts(Long financialYearId) {
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return accountRepository.findAll()
                .stream()
                .map(account -> mapToDTO(account, financialYear))
                .collect(Collectors.toList());
    }

    // =========================
    // GET ACTIVE ACCOUNTS
    // =========================

    @Transactional(readOnly = true)
    public List<AccountDTO> getActiveAccounts() {
        return getActiveAccounts(null);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getActiveAccounts(Long financialYearId) {
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return accountRepository.findByActiveTrue()
                .stream()
                .map(account -> mapToDTO(account, financialYear))
                .collect(Collectors.toList());
    }

    // =========================
    // GET ACCOUNTS BY TYPE
    // =========================

    @Transactional(readOnly = true)
    public List<AccountDTO> getAccountsByType(AccountType type) {
        return getAccountsByType(type, null);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> getAccountsByType(AccountType type, Long financialYearId) {
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return accountRepository.findByType(type)
                .stream()
                .map(account -> mapToDTO(account, financialYear))
                .collect(Collectors.toList());
    }

    // =========================
    // GET ACCOUNT BY ID
    // =========================

    @Transactional(readOnly = true)
    public AccountDTO getAccountById(Long id) {
        return getAccountById(id, null);
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountById(Long id, Long financialYearId) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return mapToDTO(account, financialYear);
    }

    // =========================
    // GET ACCOUNT BY CODE
    // =========================

    @Transactional(readOnly = true)
    public AccountDTO getAccountByCode(String code) {
        return getAccountByCode(code, null);
    }

    @Transactional(readOnly = true)
    public AccountDTO getAccountByCode(String code, Long financialYearId) {
        Account account = accountRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Account not found with code: " + code));
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return mapToDTO(account, financialYear);
    }

    // =========================
    // SEARCH ACCOUNTS
    // =========================

    @Transactional(readOnly = true)
    public List<AccountDTO> searchAccounts(String search, AccountType type) {
        return searchAccounts(search, type, null);
    }

    @Transactional(readOnly = true)
    public List<AccountDTO> searchAccounts(String search, AccountType type, Long financialYearId) {
        List<Account> accounts;

        if (type != null) {
            accounts = accountRepository.searchAccountsByType(type, search);
        } else {
            accounts = accountRepository.searchAccounts(search);
        }

        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return accounts.stream()
                .map(account -> mapToDTO(account, financialYear))
                .collect(Collectors.toList());
    }

    // =========================
    // CREATE, UPDATE, DELETE
    // =========================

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

        if (request.getParentAccountId() != null) {
            Account parentAccount = accountRepository.findById(request.getParentAccountId())
                    .orElseThrow(() -> new RuntimeException(
                            "Parent account not found with id: " + request.getParentAccountId()));
            account.setParentAccount(parentAccount);
        }

        account = accountRepository.save(account);

        FinancialYear currentYear = resolveFinancialYear(null);
        return mapToDTO(account, currentYear);
    }

    @Transactional
    public AccountDTO updateAccount(Long id, UpdateAccountRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        if (request.getCode() != null && !request.getCode().equals(account.getCode())) {
            if (accountRepository.existsByCodeAndIdNot(request.getCode(), id)) {
                throw new RuntimeException(
                        "Account with code " + request.getCode() + " already exists");
            }
            account.setCode(request.getCode());
        }

        account.setName(request.getName());

        boolean hasTransactions = voucherEntryRepository.existsByAccountId(id);

        if (request.getType() != null && request.getType() != account.getType()) {
            if (hasTransactions) {
                throw new RuntimeException(
                        "Account type cannot be changed because transactions exist for this account");
            }
            account.setType(request.getType());
        }

        if (request.isParentAccountIdProvided()) {
            Long currentParentId = account.getParentAccount() == null
                    ? null
                    : account.getParentAccount().getId();
            Long requestedParentId = request.getParentAccountId();

            if (!java.util.Objects.equals(currentParentId, requestedParentId)) {
                if (hasTransactions) {
                    throw new RuntimeException(
                            "Parent account cannot be changed because transactions exist for this account");
                }

                Account parentAccount = null;
                if (requestedParentId != null) {
                    if (id.equals(requestedParentId)) {
                        throw new RuntimeException("An account cannot be its own parent");
                    }
                    parentAccount = accountRepository.findById(requestedParentId)
                            .orElseThrow(() -> new RuntimeException(
                                    "Parent account not found with id: " + requestedParentId));
                    if (isCircularReference(account, parentAccount)) {
                        throw new RuntimeException("Cannot set parent account because it creates a circular hierarchy");
                    }
                }
                account.setParentAccount(parentAccount);
            }
        }

        if (request.getActive() != null) {
            account.setActive(request.getActive());
        }

        account = accountRepository.save(account);

        FinancialYear currentYear = resolveFinancialYear(null);
        return mapToDTO(account, currentYear);
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        if (!account.getSubAccounts().isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete account with sub-accounts. Delete sub-accounts first.");
        }

        if (voucherEntryRepository.existsByAccountId(id)) {
            throw new RuntimeException(
                    "Cannot delete account because transactions exist for this account");
        }

        if (openingBalanceRepository.existsByAccountId(id)) {
            throw new RuntimeException(
                    "Cannot delete account because opening balances exist for this account");
        }

        accountRepository.delete(account);
    }

    // =========================
    // ACCOUNT SUMMARY
    // =========================

    @Transactional(readOnly = true)
    public AccountSummaryDTO getAccountSummary() {
        return getAccountSummary(null);
    }

    @Transactional(readOnly = true)
    public AccountSummaryDTO getAccountSummary(Long financialYearId) {

        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        List<Account> accounts = accountRepository.findAll();

        BigDecimal assetTotal = calculateTotalByType(accounts, AccountType.ASSET, financialYear);
        BigDecimal liabilityTotal = calculateTotalByType(accounts, AccountType.LIABILITY, financialYear);
        BigDecimal incomeTotal = calculateTotalByType(accounts, AccountType.INCOME, financialYear);
        BigDecimal expenseTotal = calculateTotalByType(accounts, AccountType.EXPENSE, financialYear);

        AccountSummaryDTO summaryDTO = new AccountSummaryDTO();
        summaryDTO.setAssetTotal(assetTotal);
        summaryDTO.setLiabilityTotal(liabilityTotal);
        summaryDTO.setIncomeTotal(incomeTotal);
        summaryDTO.setExpenseTotal(expenseTotal);
        summaryDTO.setTotalAccounts(accounts.size());

        return summaryDTO;
    }

    // =========================
    // ACCOUNT BALANCE
    // =========================

    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId) {
        FinancialYear financialYear = resolveFinancialYear(null);
        return getAccountBalance(accountId, financialYear);
    }

    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId, FinancialYear financialYear) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        BigDecimal openingBalance = openingBalanceRepository
                .findByAccountAndFinancialYear(account, financialYear)
                .map(AccountOpeningBalance::getOpeningBalance)
                .orElse(BigDecimal.ZERO);

        DebitCreditSum sums = voucherEntryRepository
                .sumDebitCreditByAccountAndDateRange(
                        accountId,
                        VoucherStatus.POSTED,
                        financialYear.getStartDateAd(),
                        financialYear.getEndDateAd());

        BigDecimal totalDebit = sums.debit();
        BigDecimal totalCredit = sums.credit();

        if (isDebitAccount(account.getType())) {
            return openingBalance
                    .add(totalDebit)
                    .subtract(totalCredit);
        } else {
            return openingBalance
                    .add(totalCredit)
                    .subtract(totalDebit);
        }
    }

    // =========================
    // OPENING BALANCE
    // =========================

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

    // =========================
    // VALIDATION HELPERS
    // =========================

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

    private boolean isDebitAccount(AccountType type) {
        return type == AccountType.ASSET || type == AccountType.EXPENSE;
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

    // =========================
    // PRIVATE HELPERS
    // =========================

    private FinancialYear resolveFinancialYear(Long financialYearId) {
        if (financialYearId != null) {
            return financialYearRepository.findById(financialYearId)
                    .orElseThrow(() -> new RuntimeException("Financial year not found with id: " + financialYearId));
        }
        return financialYearRepository.findCurrentFinancialYear()
                .orElseThrow(() -> new RuntimeException("No active financial year found"));
    }

    private BigDecimal calculateTotalByType(
            List<Account> accounts,
            AccountType type,
            FinancialYear financialYear) {

        return accounts.stream()
                .filter(a -> a.getType() == type)
                .filter(this::isLeafAccount)
                .map(a -> getAccountBalance(a.getId(), financialYear))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private AccountDTO mapToDTO(Account account, FinancialYear financialYear) {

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

        // Balance (only leaf accounts get balance)
        if (isLeafAccount(account)) {
            dto.setBalance(getAccountBalance(account.getId(), financialYear));
        } else {
            dto.setBalance(BigDecimal.ZERO);
        }

        // ADD THIS LINE
        dto.setFiscalYearLabel(financialYear.getFiscalYearLabel());

        return dto;
    }
}

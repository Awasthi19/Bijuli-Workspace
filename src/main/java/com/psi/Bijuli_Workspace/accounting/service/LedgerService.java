package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.AccountDTO;
import com.psi.Bijuli_Workspace.accounting.dto.ledger.LedgerDTO;
import com.psi.Bijuli_Workspace.accounting.dto.ledger.LedgerEntryDTO;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;
import com.psi.Bijuli_Workspace.accounting.repository.AccountOpeningBalanceRepository;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;
import com.psi.Bijuli_Workspace.accounting.repository.VoucherEntryRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final VoucherEntryRepository voucherEntryRepository;
    private final AccountOpeningBalanceRepository openingBalanceRepository;
    private final FinancialYearRepository financialYearRepository;

    public LedgerService(AccountRepository accountRepository,
            VoucherEntryRepository voucherEntryRepository,
            AccountOpeningBalanceRepository openingBalanceRepository,
            FinancialYearRepository financialYearRepository) {
        this.accountRepository = accountRepository;
        this.voucherEntryRepository = voucherEntryRepository;
        this.openingBalanceRepository = openingBalanceRepository;
        this.financialYearRepository = financialYearRepository;
    }

    // =========================
    // PUBLIC APIs
    // =========================

    @Transactional(readOnly = true)
    public LedgerDTO getLedger(Long accountId) {
        return getLedger(accountId, null);
    }

    @Transactional(readOnly = true)
    public LedgerDTO getLedger(Long accountId, Long financialYearId) {
        Account account = getAccount(accountId);
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return generateLedger(account, financialYear, null, null);
    }

    @Transactional(readOnly = true)
    public LedgerDTO getLedgerByDateRange(Long accountId,
            LocalDate startDate,
            LocalDate endDate) {
        return getLedgerByDateRange(accountId, startDate, endDate, null);
    }

    @Transactional(readOnly = true)
    public LedgerDTO getLedgerByDateRange(Long accountId,
            LocalDate startDate,
            LocalDate endDate,
            Long financialYearId) {
        Account account = getAccount(accountId);
        FinancialYear financialYear = resolveFinancialYear(financialYearId);
        return generateLedger(account, financialYear, startDate, endDate);
    }

    // =========================
    // CORE LOGIC
    // =========================

    private LedgerDTO generateLedger(Account account,
            FinancialYear financialYear,
            LocalDate startDate,
            LocalDate endDate) {

        // ---- Opening Balance ----
        BigDecimal openingBalance = openingBalanceRepository
                .findByAccountAndFinancialYear(account, financialYear)
                .map(AccountOpeningBalance::getOpeningBalance)
                .orElse(BigDecimal.ZERO);

        List<VoucherEntry> voucherEntries;

        if (startDate != null && endDate != null) {
            voucherEntries = voucherEntryRepository
                    .findPostedByAccountAndDateRange(
                            account.getId(),
                            VoucherStatus.POSTED,
                            startDate,
                            endDate);
        } else {
            voucherEntries = voucherEntryRepository
                    .findPostedByAccount(
                            account.getId(),
                            VoucherStatus.POSTED);
        }

        List<LedgerEntryDTO> ledgerEntries = new ArrayList<>();
        BigDecimal runningBalance = openingBalance;

        // ---- Opening Entry ----
        ledgerEntries.add(createOpeningEntry(account, openingBalance, startDate));

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        if (isDebitAccount(account.getType())) {
            totalDebit = totalDebit.add(openingBalance);
        } else {
            totalCredit = totalCredit.add(openingBalance);
        }

        // ---- Voucher Entries ----
        for (VoucherEntry vEntry : voucherEntries) {

            if (isDebitAccount(account.getType())) {
                runningBalance = runningBalance
                        .add(vEntry.getDebit())
                        .subtract(vEntry.getCredit());
            } else {
                runningBalance = runningBalance
                        .add(vEntry.getCredit())
                        .subtract(vEntry.getDebit());
            }

            LedgerEntryDTO ledgerEntry = new LedgerEntryDTO();
            ledgerEntry.setDate(vEntry.getVoucher().getVoucherDate());
            ledgerEntry.setDateBs(BSDateConverter.convertADToBSString(vEntry.getVoucher().getVoucherDate()));
            ledgerEntry.setVoucherNo(vEntry.getVoucher().getVoucherNo());
            ledgerEntry.setDescription(vEntry.getVoucher().getDescription());
            ledgerEntry.setDebit(vEntry.getDebit());
            ledgerEntry.setCredit(vEntry.getCredit());
            ledgerEntry.setBalance(runningBalance);

            ledgerEntries.add(ledgerEntry);

            totalDebit = totalDebit.add(vEntry.getDebit());
            totalCredit = totalCredit.add(vEntry.getCredit());
        }

        // ---- Account DTO ----
        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setId(account.getId());
        accountDTO.setCode(account.getCode());
        accountDTO.setName(account.getName());
        accountDTO.setType(account.getType());
        accountDTO.setFormNo(account.getFormNo());
        accountDTO.setActive(account.getActive());

        // ---- Ledger DTO ----
        LedgerDTO ledgerDTO = new LedgerDTO();
        ledgerDTO.setAccount(accountDTO);
        ledgerDTO.setFiscalYearLabel(financialYear.getFiscalYearLabel());
        ledgerDTO.setEntries(ledgerEntries);
        ledgerDTO.setOpeningBalance(openingBalance);
        ledgerDTO.setTotalDebit(totalDebit);
        ledgerDTO.setTotalCredit(totalCredit);
        ledgerDTO.setClosingBalance(runningBalance);

        return ledgerDTO;
    }

    // =========================
    // HELPERS
    // =========================

    private LedgerEntryDTO createOpeningEntry(Account account,
            BigDecimal openingBalance,
            LocalDate startDate) {

        LedgerEntryDTO entry = new LedgerEntryDTO();
        entry.setDate(startDate != null ? startDate : LocalDate.now());
        entry.setVoucherNo("-");
        entry.setDescription("Opening Balance");

        if (isDebitAccount(account.getType())) {
            entry.setDebit(openingBalance);
            entry.setCredit(BigDecimal.ZERO);
        } else {
            entry.setDebit(BigDecimal.ZERO);
            entry.setCredit(openingBalance);
        }

        entry.setBalance(openingBalance);
        return entry;
    }

    private Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
    }

    private FinancialYear resolveFinancialYear(Long financialYearId) {
        if (financialYearId != null) {
            return financialYearRepository.findById(financialYearId)
                    .orElseThrow(() ->
                            new RuntimeException("Financial year not found with id: " + financialYearId));
        }
        return financialYearRepository.findCurrentFinancialYear()
                .orElseThrow(() ->
                        new RuntimeException("No active financial year found"));
    }

    private boolean isDebitAccount(AccountType type) {
        return type == AccountType.ASSET || type == AccountType.EXPENSE;
    }
}

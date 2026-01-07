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
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.VoucherEntryRepository;

@Service
public class LedgerService {

    private final AccountRepository accountRepository;
    private final VoucherEntryRepository voucherEntryRepository;

    public LedgerService(AccountRepository accountRepository,
                         VoucherEntryRepository voucherEntryRepository) {
        this.accountRepository = accountRepository;
        this.voucherEntryRepository = voucherEntryRepository;
    }

    @Transactional(readOnly = true)
    public LedgerDTO getLedger(Long accountId) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        return generateLedger(account, null, null);
    }

    @Transactional(readOnly = true)
    public LedgerDTO getLedgerByDateRange(Long accountId,
                                         LocalDate startDate,
                                         LocalDate endDate) {
        Account account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        return generateLedger(account, startDate, endDate);
    }

    private LedgerDTO generateLedger(Account account,
                                     LocalDate startDate,
                                     LocalDate endDate) {

        List<VoucherEntry> voucherEntries;

        if (startDate != null && endDate != null) {
            voucherEntries = voucherEntryRepository
                .findByAccountIdAndDateRange(account.getId(), startDate, endDate);
        } else {
            voucherEntries = voucherEntryRepository
                .findByAccountIdOrderByDate(account.getId());
        }

        List<LedgerEntryDTO> ledgerEntries = new ArrayList<>();
        BigDecimal runningBalance;

        // Opening balance
        BigDecimal openingBalance = account.getBalance();

        LedgerEntryDTO openingEntry = new LedgerEntryDTO();
        openingEntry.setDate(startDate != null
                ? startDate
                : LocalDate.now().withDayOfMonth(1));
        openingEntry.setVoucherNo("-");
        openingEntry.setDescription("Opening Balance");

        if (isDebitAccount(account.getType())) {
            openingEntry.setDebit(openingBalance);
            openingEntry.setCredit(BigDecimal.ZERO);
        } else {
            openingEntry.setDebit(BigDecimal.ZERO);
            openingEntry.setCredit(openingBalance);
        }

        openingEntry.setBalance(openingBalance);

        ledgerEntries.add(openingEntry);
        runningBalance = openingBalance;

        BigDecimal totalDebit = openingEntry.getDebit();
        BigDecimal totalCredit = openingEntry.getCredit();

        // Voucher entries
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
            ledgerEntry.setVoucherNo(vEntry.getVoucher().getVoucherNo());
            ledgerEntry.setDescription(vEntry.getVoucher().getDescription());
            ledgerEntry.setDebit(vEntry.getDebit());
            ledgerEntry.setCredit(vEntry.getCredit());
            ledgerEntry.setBalance(runningBalance);

            ledgerEntries.add(ledgerEntry);

            totalDebit = totalDebit.add(vEntry.getDebit());
            totalCredit = totalCredit.add(vEntry.getCredit());
        }

        AccountDTO accountDTO = new AccountDTO();
        accountDTO.setId(account.getId());
        accountDTO.setCode(account.getCode());
        accountDTO.setName(account.getName());
        accountDTO.setType(account.getType());
        accountDTO.setFormNo(account.getFormNo());
        accountDTO.setBalance(account.getBalance());
        accountDTO.setActive(account.getActive());

        LedgerDTO ledgerDTO = new LedgerDTO();
        ledgerDTO.setAccount(accountDTO);
        ledgerDTO.setEntries(ledgerEntries);
        ledgerDTO.setTotalDebit(totalDebit);
        ledgerDTO.setTotalCredit(totalCredit);
        ledgerDTO.setOpeningBalance(openingBalance);
        ledgerDTO.setClosingBalance(runningBalance);

        return ledgerDTO;
    }

    private boolean isDebitAccount(AccountType type) {
        return type == AccountType.ASSET || type == AccountType.EXPENSE;
    }
}

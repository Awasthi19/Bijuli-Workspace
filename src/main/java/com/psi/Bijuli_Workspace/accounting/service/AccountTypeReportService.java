package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.report.AccountReportData;
import com.psi.Bijuli_Workspace.accounting.dto.report.AccountTypeReportDTO;
import com.psi.Bijuli_Workspace.accounting.dto.report.VoucherEntryData;
import com.psi.Bijuli_Workspace.accounting.enums.AccountType;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.AccountOpeningBalance;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;
import com.psi.Bijuli_Workspace.accounting.repository.AccountOpeningBalanceRepository;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;
import com.psi.Bijuli_Workspace.accounting.repository.VoucherEntryRepository;

@Service
public class AccountTypeReportService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private VoucherEntryRepository voucherEntryRepository;

    @Autowired
    private AccountOpeningBalanceRepository openingBalanceRepository;

    @Autowired
    private FinancialYearRepository financialYearRepository;

    @Transactional(readOnly = true)
    public AccountTypeReportDTO generateAccountTypeReport(
            AccountType accountType,
            LocalDate startDate,
            LocalDate endDate) {
        return generateAccountTypeReport(accountType, null, startDate, endDate);
    }

    @Transactional(readOnly = true)
    public AccountTypeReportDTO generateAccountTypeReport(
            AccountType accountType,
            Long financialYearId,
            LocalDate startDate,
            LocalDate endDate) {

        // Get financial year
        FinancialYear financialYear = resolveFinancialYear(financialYearId);

        // Use financial year dates if not provided
        LocalDate reportStartDate = startDate != null ? startDate : financialYear.getStartDateAd();
        LocalDate reportEndDate = endDate != null ? endDate : financialYear.getEndDateAd();

        // Get all accounts of this type
        List<Account> accounts = accountRepository.findByTypeOrderByCodeAsc(accountType);

        AccountTypeReportDTO reportDTO = new AccountTypeReportDTO();
        reportDTO.setAccountType(accountType);
        reportDTO.setAccountTypeName(accountType.getNepaliName());
        reportDTO.setFinancialYearLabel(financialYear.getFiscalYearLabel());
        reportDTO.setStartDate(reportStartDate);
        reportDTO.setEndDate(reportEndDate);

        List<AccountReportData> accountDataList = new ArrayList<>();
        BigDecimal grandTotalDebit = BigDecimal.ZERO;
        BigDecimal grandTotalCredit = BigDecimal.ZERO;
        BigDecimal grandTotalBalance = BigDecimal.ZERO;

        for (Account account : accounts) {
            AccountReportData accountData = new AccountReportData();
            accountData.setAccountId(account.getId());
            accountData.setAccountCode(account.getCode());
            accountData.setAccountName(account.getName());
            accountData.setParentAccountId(
                    account.getParentAccount() != null ? account.getParentAccount().getId() : null);
            accountData.setParentAccountName(
                    account.getParentAccount() != null ? account.getParentAccount().getName() : null);
            accountData.setHasSubAccounts(!account.getSubAccounts().isEmpty());

            // Get opening balance
            BigDecimal openingBalance = getOpeningBalance(account.getId(), financialYear.getId());
            accountData.setOpeningBalance(openingBalance);

            // Get all entries for this account within date range
            List<VoucherEntry> entries = voucherEntryRepository
                    .findByAccountAndDateRange(account.getId(), reportStartDate, reportEndDate);

            // Sort entries by voucher date
            entries.sort(Comparator.comparing(e -> e.getVoucher().getVoucherDate()));

            // Calculate running balance
            BigDecimal runningBalance = openingBalance;
            List<VoucherEntryData> entryDataList = new ArrayList<>();
            BigDecimal totalDebit = BigDecimal.ZERO;
            BigDecimal totalCredit = BigDecimal.ZERO;

            for (VoucherEntry entry : entries) {
                VoucherEntryData entryData = new VoucherEntryData();
                entryData.setEntryId(entry.getId());
                entryData.setVoucherId(entry.getVoucher().getId());
                entryData.setVoucherNo(entry.getVoucher().getVoucherNo());
                entryData.setVoucherDate(entry.getVoucher().getVoucherDate());
                entryData.setDescription(entry.getVoucher().getDescription());
                entryData.setDebit(entry.getDebit());
                entryData.setCredit(entry.getCredit());
                entryData.setRemarks(entry.getRemarks());

                // Calculate running balance based on account type
                if (accountType == AccountType.ASSET || accountType == AccountType.EXPENSE) {
                    runningBalance = runningBalance
                            .add(entry.getDebit() != null ? entry.getDebit() : BigDecimal.ZERO)
                            .subtract(entry.getCredit() != null ? entry.getCredit() : BigDecimal.ZERO);
                } else {
                    runningBalance = runningBalance
                            .add(entry.getCredit() != null ? entry.getCredit() : BigDecimal.ZERO)
                            .subtract(entry.getDebit() != null ? entry.getDebit() : BigDecimal.ZERO);
                }

                entryData.setRunningBalance(runningBalance);
                entryDataList.add(entryData);

                totalDebit = totalDebit.add(entry.getDebit() != null ? entry.getDebit() : BigDecimal.ZERO);
                totalCredit = totalCredit.add(entry.getCredit() != null ? entry.getCredit() : BigDecimal.ZERO);
            }

            accountData.setEntries(entryDataList);
            accountData.setTotalDebit(totalDebit);
            accountData.setTotalCredit(totalCredit);
            accountData.setClosingBalance(runningBalance);

            accountDataList.add(accountData);

            // Add to grand totals
            grandTotalDebit = grandTotalDebit.add(totalDebit);
            grandTotalCredit = grandTotalCredit.add(totalCredit);
            grandTotalBalance = grandTotalBalance.add(runningBalance);
        }

        reportDTO.setAccounts(accountDataList);
        reportDTO.setGrandTotalDebit(grandTotalDebit);
        reportDTO.setGrandTotalCredit(grandTotalCredit);
        reportDTO.setGrandTotalBalance(grandTotalBalance);

        return reportDTO;
    }

    private BigDecimal getOpeningBalance(Long accountId, Long financialYearId) {
        return openingBalanceRepository
                .findByAccountIdAndFinancialYearId(accountId, financialYearId)
                .map(AccountOpeningBalance::getOpeningBalance)
                .orElse(BigDecimal.ZERO);
    }

    private FinancialYear resolveFinancialYear(Long financialYearId) {
        if (financialYearId != null) {
            return financialYearRepository.findById(financialYearId)
                    .orElseThrow(() -> new RuntimeException("Financial year not found with id: " + financialYearId));
        }
        return financialYearRepository.findCurrentFinancialYear()
                .orElseThrow(() -> new RuntimeException("No active financial year found"));
    }


    
}

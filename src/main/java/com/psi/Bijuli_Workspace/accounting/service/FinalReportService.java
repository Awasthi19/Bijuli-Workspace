package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.accounting.dto.account.DebitCreditSum;
import com.psi.Bijuli_Workspace.accounting.dto.report.FinalReportDTO;
import com.psi.Bijuli_Workspace.accounting.dto.report.FinalReportDTO.AccountReportDetailDTO;
import com.psi.Bijuli_Workspace.accounting.dto.report.FinalReportDTO.VoucherEntryDetailDTO;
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
public class FinalReportService {

    private final AccountRepository accountRepository;
    private final FinancialYearRepository financialYearRepository;
    private final AccountOpeningBalanceRepository openingBalanceRepository;
    private final VoucherEntryRepository voucherEntryRepository;

    public FinalReportService(
            AccountRepository accountRepository,
            FinancialYearRepository financialYearRepository,
            AccountOpeningBalanceRepository openingBalanceRepository,
            VoucherEntryRepository voucherEntryRepository) {
        this.accountRepository = accountRepository;
        this.financialYearRepository = financialYearRepository;
        this.openingBalanceRepository = openingBalanceRepository;
        this.voucherEntryRepository = voucherEntryRepository;
    }

    @Transactional(readOnly = true)
    public FinalReportDTO generateFinalReport(
            AccountType accountType,
            Long financialYearId,
            String startDateBs,
            String endDateBs) {

        // Get financial year
        FinancialYear financialYear = financialYearRepository.findById(financialYearId)
                .orElseThrow(() -> new RuntimeException("Financial year not found with id: " + financialYearId));

        // Convert BS dates to AD using static methods
        LocalDate startDateAd = startDateBs != null
                ? BSDateConverter.convertBSToADString(startDateBs)
                : financialYear.getStartDateAd();

        LocalDate endDateAd = endDateBs != null
                ? BSDateConverter.convertBSToADString(endDateBs)
                : financialYear.getEndDateAd();

        // If BS dates not provided, convert from financial year dates
        String effectiveStartDateBs = startDateBs != null
                ? startDateBs
                : BSDateConverter.convertADToBSString(financialYear.getStartDateAd());

        String effectiveEndDateBs = endDateBs != null
                ? endDateBs
                : BSDateConverter.convertADToBSString(financialYear.getEndDateAd());

        // Get all accounts of this type
        List<Account> accounts = accountRepository.findByType(accountType);

        // Initialize report DTO
        FinalReportDTO report = new FinalReportDTO();
        report.setAccountType(accountType);
        report.setAccountTypeNepali(accountType.getNepaliName()+"- Form "+accountType.getDefaultFormNo());
        report.setAccountTypeEnglish(accountType.getEnglishName());
        report.setFinancialYearId(financialYearId);
        report.setFiscalYearLabel(financialYear.getFiscalYearLabel());

        // Set dates (both BS and AD)
        report.setStartDateBs(effectiveStartDateBs);
        report.setStartDateAd(startDateAd);
        report.setEndDateBs(effectiveEndDateBs);
        report.setEndDateAd(endDateAd);

        LocalDate today = LocalDate.now();
        report.setReportGeneratedDateBs(BSDateConverter.convertADToBSString(today));
        report.setReportGeneratedDateAd(today);

        // Process each account
        List<AccountReportDetailDTO> accountDetails = new ArrayList<>();
        BigDecimal totalOpeningBalance = BigDecimal.ZERO;
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal totalClosingBalance = BigDecimal.ZERO;
        int leafAccountsCount = 0;
        int activeAccountsCount = 0;

        for (Account account : accounts) {
            AccountReportDetailDTO accountDetail = processAccount(
                    account, financialYear, startDateAd, endDateAd);

            accountDetails.add(accountDetail);

            if (account.getActive()) {
                activeAccountsCount++;
            }

            // Only sum leaf accounts to avoid double counting
            if (!accountDetail.getHasSubAccounts()) {
                leafAccountsCount++;
                totalOpeningBalance = totalOpeningBalance.add(accountDetail.getOpeningBalance());
                totalDebit = totalDebit.add(accountDetail.getTotalDebit());
                totalCredit = totalCredit.add(accountDetail.getTotalCredit());
                totalClosingBalance = totalClosingBalance.add(accountDetail.getClosingBalance());
            }
        }

        // Sort accounts by code with natural ordering (160, 160-1, 160-4)
        accountDetails.sort(Comparator.comparing(
                AccountReportDetailDTO::getAccountCode,
                this::compareAccountCodes));

        report.setAccounts(accountDetails);
        report.setTotalAccountsCount(accounts.size());
        report.setLeafAccountsCount(leafAccountsCount);
        report.setActiveAccountsCount(activeAccountsCount);
        report.setTotalOpeningBalance(totalOpeningBalance);
        report.setTotalDebit(totalDebit);
        report.setTotalCredit(totalCredit);
        report.setTotalClosingBalance(totalClosingBalance);

        return report;
    }

    private AccountReportDetailDTO processAccount(
            Account account,
            FinancialYear financialYear,
            LocalDate startDate,
            LocalDate endDate) {

        AccountReportDetailDTO detail = new AccountReportDetailDTO();

        // Basic account info
        detail.setAccountId(account.getId());
        detail.setAccountCode(account.getCode());
        detail.setAccountName(account.getName());
        detail.setFormNo(account.getFormNo());
        detail.setActive(account.getActive());

        // Parent account info
        if (account.getParentAccount() != null) {
            detail.setParentAccountId(account.getParentAccount().getId());
            detail.setParentAccountName(account.getParentAccount().getName());
        }

        // Hierarchy info
        boolean hasSubAccounts = account.getSubAccounts() != null && !account.getSubAccounts().isEmpty();
        detail.setHasSubAccounts(hasSubAccounts);
        detail.setLevel(calculateAccountLevel(account));
        detail.setFullPath(buildAccountPath(account));

        // Get opening balance
        BigDecimal openingBalance = openingBalanceRepository
                .findByAccountAndFinancialYear(account, financialYear)
                .map(AccountOpeningBalance::getOpeningBalance)
                .orElse(BigDecimal.ZERO);
        detail.setOpeningBalance(openingBalance);

        // Get voucher entries for this account within date range
        List<VoucherEntry> entries = voucherEntryRepository
                .findByAccountAndVoucherStatusAndVoucherDateBetween(
                        account,
                        VoucherStatus.POSTED,
                        startDate,
                        endDate);

        detail.setTransactionCount(entries.size());

        // Set first and last transaction dates
        if (!entries.isEmpty()) {
            LocalDate firstDate = entries.get(0).getVoucher().getVoucherDate();
            LocalDate lastDate = entries.get(entries.size() - 1).getVoucher().getVoucherDate();

            detail.setFirstTransactionDateBs(BSDateConverter.convertADToBSString(firstDate));
            detail.setFirstTransactionDateAd(firstDate);
            detail.setLastTransactionDateBs(BSDateConverter.convertADToBSString(lastDate));
            detail.setLastTransactionDateAd(lastDate);
        }

        // Process voucher entries with running balance
        BigDecimal runningBalance = openingBalance;
        List<VoucherEntryDetailDTO> entryDetails = new ArrayList<>();

        // **ADD OPENING BALANCE ENTRY FIRST**
        VoucherEntryDetailDTO openingEntry = createOpeningBalanceEntry(
                account, openingBalance, startDate);
        entryDetails.add(openingEntry);

        // Then add all voucher entries
        for (VoucherEntry entry : entries) {
            VoucherEntryDetailDTO entryDto = mapVoucherEntryToDTO(entry);

            // Calculate running balance
            if (isDebitAccount(account.getType())) {
                runningBalance = runningBalance.add(entry.getDebit()).subtract(entry.getCredit());
            } else {
                runningBalance = runningBalance.add(entry.getCredit()).subtract(entry.getDebit());
            }

            entryDto.setBalance(runningBalance);
            entryDetails.add(entryDto);
        }

        detail.setVoucherEntries(entryDetails);

        // Calculate totals
        DebitCreditSum sums = voucherEntryRepository
                .sumDebitCreditByAccountAndDateRange(
                        account.getId(),
                        VoucherStatus.POSTED,
                        startDate,
                        endDate);

        BigDecimal totalDebit = sums.debit();
        BigDecimal totalCredit = sums.credit();

        detail.setTotalDebit(totalDebit);
        detail.setTotalCredit(totalCredit);

        // Calculate closing balance
        BigDecimal closingBalance;
        if (isDebitAccount(account.getType())) {
            closingBalance = openingBalance.add(totalDebit).subtract(totalCredit);
        } else {
            closingBalance = openingBalance.add(totalCredit).subtract(totalDebit);
        }
        detail.setClosingBalance(closingBalance);

        return detail;
    }

    /**
     * Create opening balance entry similar to LedgerService
     */
    private VoucherEntryDetailDTO createOpeningBalanceEntry(
            Account account,
            BigDecimal openingBalance,
            LocalDate startDate) {

        VoucherEntryDetailDTO entry = new VoucherEntryDetailDTO();

        entry.setEntryId(null);
        entry.setVoucherId(null);
        entry.setVoucherNo("-");
        entry.setVoucherDateAd(startDate);
        entry.setVoucherDateBs(BSDateConverter.convertADToBSString(startDate));
        entry.setVoucherDescription("Opening Balance");
        entry.setVoucherStatus("OPENING");
        entry.setRemarks(null);

        // Set debit/credit based on account type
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

    private VoucherEntryDetailDTO mapVoucherEntryToDTO(VoucherEntry entry) {
        VoucherEntryDetailDTO dto = new VoucherEntryDetailDTO();

        dto.setEntryId(entry.getId());
        dto.setVoucherId(entry.getVoucher().getId());
        dto.setVoucherNo(entry.getVoucher().getVoucherNo());

        LocalDate voucherDate = entry.getVoucher().getVoucherDate();
        dto.setVoucherDateBs(BSDateConverter.convertADToBSString(voucherDate));
        dto.setVoucherDateAd(voucherDate);

        dto.setVoucherDescription(entry.getVoucher().getDescription());
        dto.setVoucherStatus(entry.getVoucher().getStatus().toString());
        dto.setDebit(entry.getDebit());
        dto.setCredit(entry.getCredit());
        dto.setRemarks(entry.getRemarks());

        return dto;
    }

    private boolean isDebitAccount(AccountType type) {
        return type == AccountType.ASSET || type == AccountType.EXPENSE;
    }

    private int calculateAccountLevel(Account account) {
        int level = 0;
        Account current = account.getParentAccount();
        while (current != null) {
            level++;
            current = current.getParentAccount();
        }
        return level;
    }

    private String buildAccountPath(Account account) {
        List<String> path = new ArrayList<>();
        Account current = account;

        while (current != null) {
            path.add(0, current.getName());
            current = current.getParentAccount();
        }

        return String.join(" > ", path);
    }

    /**
     * Natural ordering comparator for account codes
     * Handles codes like: 160, 160-1, 160-4, 160-10, 161, 161-1
     * Result: 160, 160-1, 160-4, 160-10, 161, 161-1
     */
    private int compareAccountCodes(String code1, String code2) {
        if (code1 == null && code2 == null)
            return 0;
        if (code1 == null)
            return -1;
        if (code2 == null)
            return 1;

        // Split by dash
        String[] parts1 = code1.split("-");
        String[] parts2 = code2.split("-");

        // Compare main part (before dash)
        try {
            Integer mainPart1 = Integer.parseInt(parts1[0]);
            Integer mainPart2 = Integer.parseInt(parts2[0]);

            int mainComparison = mainPart1.compareTo(mainPart2);
            if (mainComparison != 0) {
                return mainComparison;
            }

            // Main parts are equal, compare sub parts
            if (parts1.length == 1 && parts2.length == 1) {
                return 0; // Both have no sub-part
            }
            if (parts1.length == 1) {
                return -1; // code1 has no sub-part (e.g., 160 comes before 160-1)
            }
            if (parts2.length == 1) {
                return 1; // code2 has no sub-part
            }

            // Both have sub-parts, compare them numerically
            Integer subPart1 = Integer.parseInt(parts1[1]);
            Integer subPart2 = Integer.parseInt(parts2[1]);
            return subPart1.compareTo(subPart2);

        } catch (NumberFormatException e) {
            // Fallback to string comparison if parsing fails
            return code1.compareTo(code2);
        }
    }
}
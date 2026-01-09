package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.psi.Bijuli_Workspace.accounting.dto.voucher.CreateVoucherRequest;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.UpdateVoucherRequest;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.VoucherDTO;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.VoucherEntryDTO;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.VoucherEntryRequest;
import com.psi.Bijuli_Workspace.accounting.enums.FinancialYearStatus;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.model.Account;
import com.psi.Bijuli_Workspace.accounting.model.FinancialYear;
import com.psi.Bijuli_Workspace.accounting.model.Voucher;
import com.psi.Bijuli_Workspace.accounting.model.VoucherEntry;
import com.psi.Bijuli_Workspace.accounting.repository.AccountRepository;
import com.psi.Bijuli_Workspace.accounting.repository.FinancialYearRepository;
import com.psi.Bijuli_Workspace.accounting.repository.VoucherRepository;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;
    private final FinancialYearRepository financialYearRepository;

    public VoucherService(VoucherRepository voucherRepository,
                          AccountRepository accountRepository,
                          AccountService accountService,
                          FinancialYearRepository financialYearRepository) {
        this.voucherRepository = voucherRepository;
        this.accountRepository = accountRepository;
        this.accountService = accountService;
        this.financialYearRepository = financialYearRepository;
    }

    // ===========================
    // READ OPERATIONS
    // ===========================

    @Transactional(readOnly = true)
    public List<VoucherDTO> getAllVouchers() {
        return voucherRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VoucherDTO getVoucherById(Long id) {
        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Voucher not found with id: " + id));
        return mapToDTO(voucher);
    }

    @Transactional(readOnly = true)
    public VoucherDTO getVoucherByNo(String voucherNo) {
        Voucher voucher = voucherRepository.findByVoucherNo(voucherNo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Voucher not found with number: " + voucherNo));
        return mapToDTO(voucher);
    }

    @Transactional(readOnly = true)
    public List<VoucherDTO> getVouchersByStatus(VoucherStatus status) {
        return voucherRepository.findByStatus(status)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VoucherDTO> getVouchersByDateRange(
            LocalDate startDate, LocalDate endDate) {
        return voucherRepository.findByVoucherDateBetween(startDate, endDate)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<VoucherDTO> searchVouchers(String search) {
        return voucherRepository.searchVouchers(search)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ===========================
    // WRITE OPERATIONS
    // ===========================

    @Transactional
    public VoucherDTO createVoucher(CreateVoucherRequest request) {

        validateVoucherEntries(request.getEntries());

        Voucher voucher = new Voucher();
        voucher.setVoucherNo(generateVoucherNumber());
        voucher.setVoucherDate(request.getVoucherDate());
        voucher.setDescription(request.getDescription());
        voucher.setStatus(VoucherStatus.DRAFT);

        for (VoucherEntryRequest entryRequest : request.getEntries()) {

            Account account = accountRepository.findById(entryRequest.getAccountId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Account not found with id: " + entryRequest.getAccountId()));

            accountService.validateAccountIsLeaf(account);

            VoucherEntry entry = new VoucherEntry();
            entry.setAccount(account);
            entry.setDebit(entryRequest.getDebit());
            entry.setCredit(entryRequest.getCredit());
            entry.setRemarks(entryRequest.getRemarks());

            voucher.addEntry(entry);
        }

        voucher.calculateTotals();
        voucherRepository.save(voucher);
        return mapToDTO(voucher);
    }

    @Transactional
    public VoucherDTO updateVoucher(Long id, UpdateVoucherRequest request) {

        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Voucher not found with id: " + id));

        if (voucher.getStatus() == VoucherStatus.POSTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update posted voucher");
        }

        // 🔒 Block update if Financial Year is CLOSED
        validateFinancialYearIsOpen(request.getVoucherDate());

        validateVoucherEntries(request.getEntries());

        voucher.setVoucherDate(request.getVoucherDate());
        voucher.setDescription(request.getDescription());
        voucher.getEntries().clear();

        for (VoucherEntryRequest entryRequest : request.getEntries()) {

            Account account = accountRepository.findById(entryRequest.getAccountId())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Account not found with id: " + entryRequest.getAccountId()));

            accountService.validateAccountIsLeaf(account);

            VoucherEntry entry = new VoucherEntry();
            entry.setAccount(account);
            entry.setDebit(entryRequest.getDebit());
            entry.setCredit(entryRequest.getCredit());
            entry.setRemarks(entryRequest.getRemarks());

            voucher.addEntry(entry);
        }

        voucher.calculateTotals();
        voucherRepository.save(voucher);
        return mapToDTO(voucher);
    }

    @Transactional
    public VoucherDTO postVoucher(Long id) {

        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Voucher not found with id: " + id));

        if (voucher.getStatus() == VoucherStatus.POSTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Voucher already posted");
        }

        // Block posting if Financial Year is CLOSED
        validateFinancialYearIsOpen(voucher.getVoucherDate());

        voucher.setStatus(VoucherStatus.POSTED);
        voucherRepository.save(voucher);
        return mapToDTO(voucher);
    }

    @Transactional
    public void deleteVoucher(Long id) {

        Voucher voucher = voucherRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Voucher not found with id: " + id));

        // 🔒 Block delete if Financial Year is CLOSED
        validateFinancialYearIsOpen(voucher.getVoucherDate());

        if (voucher.getStatus() == VoucherStatus.POSTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete posted voucher");
        }

        voucherRepository.delete(voucher);
    }

    // ===========================
    // FINANCIAL YEAR VALIDATION
    // ===========================

    private void validateFinancialYearIsOpen(LocalDate voucherDate) {

        FinancialYear fy = financialYearRepository
                .findByStartDateAdLessThanEqualAndEndDateAdGreaterThanEqual(
                        voucherDate, voucherDate)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No financial year found for voucher date: " + voucherDate));

        if (fy.getStatus() == FinancialYearStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.LOCKED,
                    "Financial year is closed for date: " + voucherDate);
        }
    }

    // ===========================
    // HELPERS
    // ===========================

    private void validateVoucherEntries(List<VoucherEntryRequest> entries) {

        BigDecimal totalDebit = entries.stream()
                .map(VoucherEntryRequest::getDebit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = entries.stream()
                .map(VoucherEntryRequest::getCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Total debit and credit must be equal. Debit: " + totalDebit + ", Credit: " + totalCredit);
        }
    }

    private String generateVoucherNumber() {

        String prefix = "VCH-" + Year.now().getValue() + "-";
        Integer maxNumber = voucherRepository.findMaxVoucherNumber(prefix);
        int nextNumber = (maxNumber != null ? maxNumber : 0) + 1;

        return String.format("%s%03d", prefix, nextNumber);
    }

    private VoucherDTO mapToDTO(Voucher voucher) {

        List<VoucherEntryDTO> entryDTOs = voucher.getEntries()
                .stream()
                .map(this::mapEntryToDTO)
                .collect(Collectors.toList());

        VoucherDTO dto = new VoucherDTO();
        dto.setId(voucher.getId());
        dto.setVoucherNo(voucher.getVoucherNo());
        dto.setVoucherDate(voucher.getVoucherDate());
        dto.setDescription(voucher.getDescription());
        dto.setEntries(entryDTOs);
        dto.setTotalDebit(voucher.getTotalDebit());
        dto.setTotalCredit(voucher.getTotalCredit());
        dto.setStatus(voucher.getStatus());

        return dto;
    }

    private VoucherEntryDTO mapEntryToDTO(VoucherEntry entry) {

        VoucherEntryDTO dto = new VoucherEntryDTO();
        dto.setId(entry.getId());
        dto.setAccountId(entry.getAccount().getId());
        dto.setAccountCode(entry.getAccount().getCode());
        dto.setAccountName(entry.getAccount().getName());
        dto.setDebit(entry.getDebit());
        dto.setCredit(entry.getCredit());
        dto.setRemarks(entry.getRemarks());

        return dto;
    }
}
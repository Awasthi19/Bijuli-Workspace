package com.psi.Bijuli_Workspace.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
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
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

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
		return getAllVouchers(null);
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> getAllVouchers(Long financialYearId) {
		FinancialYear fy = resolveFinancialYear(financialYearId);

		return voucherRepository.findByFinancialYearId(fy.getId())
				.stream()
				.map(this::mapToDTO)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public VoucherDTO getVoucherById(Long id, Long financialYearId) {

		FinancialYear fy = resolveFinancialYear(financialYearId);

		Voucher voucher = voucherRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with id: " + id));

		if (!voucher.getFinancialYear().getId().equals(fy.getId())) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,
					"Voucher does not belong to selected financial year");
		}

		return mapToDTO(voucher);
	}

	@Transactional(readOnly = true)
	public VoucherDTO getVoucherByNo(String voucherNo) {
		Voucher voucher = voucherRepository.findByVoucherNo(voucherNo)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with number: " + voucherNo));
		return mapToDTO(voucher);
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> getVouchersByStatus(VoucherStatus status) {
		return getVouchersByStatus(status, null);
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> getVouchersByStatus(VoucherStatus status, Long financialYearId) {
		FinancialYear fy = resolveFinancialYear(financialYearId);

		return voucherRepository
				.findByStatusAndFinancialYearId(status, fy.getId())
				.stream()
				.map(this::mapToDTO)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> getVouchersByDateRange(LocalDate startDate, LocalDate endDate) {

		return voucherRepository.findByVoucherDateBetween(
				startDate,
				endDate)
				.stream()
				.map(this::mapToDTO)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> searchVouchers(String search) {
		return searchVouchers(search, null);
	}

	@Transactional(readOnly = true)
	public List<VoucherDTO> searchVouchers(String search, Long financialYearId) {
		FinancialYear financialYear = resolveFinancialYear(financialYearId);

		return voucherRepository.searchVouchers(
				financialYear.getId(),
				VoucherStatus.POSTED,
				search)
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
		LocalDate adVoucherDate = BSDateConverter.convertBSToADString(request.getVoucherDate());

		FinancialYear fy = validateAndGetOpenFinancialYear(adVoucherDate);

		Voucher voucher = new Voucher();
		voucher.setVoucherNo(generateVoucherNumber(fy));
		voucher.setVoucherDate(adVoucherDate);
		voucher.setDescription(request.getDescription());
		voucher.setStatus(VoucherStatus.DRAFT);
		voucher.setFinancialYear(fy);

		for (VoucherEntryRequest entryRequest : request.getEntries()) {

			Account account = accountRepository.findById(entryRequest.getAccountId())
					.orElseThrow(() -> new ResponseStatusException(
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
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with id: " + id));

		if (voucher.getStatus() == VoucherStatus.POSTED) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Cannot update posted voucher");
		}

		LocalDate adVoucherDate = BSDateConverter.convertBSToADString(request.getVoucherDate());

		FinancialYear newFy = validateAndGetOpenFinancialYear(adVoucherDate);

		if (!voucher.getFinancialYear().getId().equals(newFy.getId())) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Voucher cannot be moved to a different financial year");
		}

		validateVoucherEntries(request.getEntries());

		voucher.setVoucherDate(adVoucherDate);
		voucher.setDescription(request.getDescription());
		voucher.getEntries().clear();

		for (VoucherEntryRequest entryRequest : request.getEntries()) {

			Account account = accountRepository.findById(entryRequest.getAccountId())
					.orElseThrow(() -> new ResponseStatusException(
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
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with id: " + id));

		if (voucher.getStatus() == VoucherStatus.POSTED) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Voucher already posted");
		}

		FinancialYear fy = validateAndGetOpenFinancialYear(voucher.getVoucherDate());

		if (!voucher.getFinancialYear().getId().equals(fy.getId())) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Voucher financial year mismatch");
		}

		voucher.setStatus(VoucherStatus.POSTED);
		voucherRepository.save(voucher);
		return mapToDTO(voucher);
	}

	@Transactional
	public void deleteVoucher(Long id) {

		Voucher voucher = voucherRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with id: " + id));

		validateAndGetOpenFinancialYear(voucher.getVoucherDate());

		if (voucher.getStatus() == VoucherStatus.POSTED) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Cannot delete posted voucher");
		}

		voucherRepository.delete(voucher);
	}

	@Transactional
	public VoucherDTO cancelVoucher(Long id) {
		Voucher voucher = voucherRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Voucher not found with id: " + id));

		if (voucher.getStatus() == VoucherStatus.CANCELLED) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Voucher already cancelled");
		}

		validateAndGetOpenFinancialYear(voucher.getVoucherDate());

		voucher.setStatus(VoucherStatus.CANCELLED);
		voucherRepository.save(voucher);
		return mapToDTO(voucher);
	}

	// ===========================
	// FINANCIAL YEAR VALIDATION
	// ===========================
	private FinancialYear validateAndGetOpenFinancialYear(LocalDate voucherDate) {
		FinancialYear fy = financialYearRepository
				.findByStartDateAdLessThanEqualAndEndDateAdGreaterThanEqual(
						voucherDate, voucherDate)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No financial year found for voucher date: " + voucherDate));

		if (fy.getStatus() == FinancialYearStatus.CLOSED) {
			throw new ResponseStatusException(
					HttpStatus.LOCKED,
					"Financial year is closed for date: " + voucherDate);
		}

		return fy;
	}

	private FinancialYear resolveFinancialYear(Long financialYearId) {
		if (financialYearId != null) {
			return financialYearRepository.findById(financialYearId)
					.orElseThrow(() -> new ResponseStatusException(
							HttpStatus.NOT_FOUND,
							"Financial year not found with id: " + financialYearId));
		}
		return financialYearRepository.findCurrentFinancialYear()
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"No active financial year found"));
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
					"Total debit and credit must be equal. Debit: " + totalDebit + ", Credit: "
							+ totalCredit);
		}
	}

	private String generateVoucherNumber(FinancialYear financialYear) {

		String fiscalYearLabel = financialYear.getFiscalYearLabel(); // "2082-83"

		String prefix = "GVN-" + fiscalYearLabel + "-";

		Integer maxNumber = voucherRepository.findMaxVoucherNumber(prefix);
		int nextNumber = (maxNumber != null ? maxNumber : 0) + 1;

		return String.format("%s%04d", prefix, nextNumber);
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
		dto.setVoucherDateBs(BSDateConverter.convertADToBSString(voucher.getVoucherDate()));
		dto.setDescription(voucher.getDescription());
		dto.setEntries(entryDTOs);
		dto.setTotalDebit(voucher.getTotalDebit());
		dto.setTotalCredit(voucher.getTotalCredit());
		dto.setStatus(voucher.getStatus());

		dto.setFiscalYearLabel(
				voucher.getFinancialYear().getFiscalYearLabel());

		return dto;
	}

	private VoucherEntryDTO mapEntryToDTO(VoucherEntry entry) {

		VoucherEntryDTO dto = new VoucherEntryDTO();
		dto.setId(entry.getId());
		dto.setAccountId(entry.getAccount().getId());
		dto.setAccountCode(entry.getAccount().getCode());
		dto.setAccountTypeNepaliName(entry.getAccount().getType().getNepaliName());
		dto.setAccountName(entry.getAccount().getName());
		dto.setDebit(entry.getDebit());
		dto.setCredit(entry.getCredit());
		dto.setRemarks(entry.getRemarks());

		return dto;
	}

}
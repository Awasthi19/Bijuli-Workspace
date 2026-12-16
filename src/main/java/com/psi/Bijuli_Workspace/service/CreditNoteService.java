package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.dto.CreditNoteReportResponse;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.CreditNote;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.ChargeDescriptionFormatter;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.math.RoundingMode;

@Service
public class CreditNoteService {
    private final CreditNoteRepository repository;
    private final VatRepository vatRepository;
    private final CbmsClient client;
    private final AuditTrailService audit;
    private final NumberGenerator numberGenerator;

    public CreditNoteService(CreditNoteRepository repository, VatRepository vatRepository,
            CbmsClient client, AuditTrailService audit, NumberGenerator numberGenerator) {
        this.repository = repository;
        this.vatRepository = vatRepository;
        this.client = client;
        this.audit = audit;
        this.numberGenerator = numberGenerator;
    }

    @Transactional
    public CreditNoteResponse createForCancellation(MeterReadingCharge invoice, String userId) {
        return repository.findFirstByOriginalInvoiceIdOrderByCreatedAtDesc(invoice.getId())
                .map(this::toResponse)
                .orElseGet(() -> createForInvoice(invoice, userId));
    }

    private CreditNoteResponse createForInvoice(MeterReadingCharge invoice, String userId) {
        if (!invoice.isSynced() && !invoice.isExported()) {
            throw new IllegalStateException("Credit note is available only after the invoice is synchronized or exported");
        }
        Vat vat = vatRepository.findByChargeId(invoice.getId()).orElse(null);
        CreditNote note = new CreditNote();
        note.setCreditNoteNumber(numberGenerator.generateCreditNoteNumber());
        note.setOriginalInvoice(invoice);
        note.setCreditNoteDate(LocalDate.now());
        note.setReason("Meter reading mismatch");
        note.setCustomerName(invoice.getCustomer() == null ? null : invoice.getCustomer().getCustomersNameEnglish());
        note.setTaxableAmount(vat == null ? BigDecimal.ZERO : money(vat.getTaxableAmount()));
        note.setVatAmount(vat == null ? BigDecimal.ZERO : money(vat.getVatAmount()));
        note.setTotal(money(invoice.getAmount()));
        note.setCreatedBy(userId);
        note.setSynced(false);
        CreditNote saved = repository.save(note);
        var customer = invoice.getCustomer();
        audit.record(AuditAction.CREDIT_NOTE_CREATED, userId, saved.getCreditNoteNumber(), saved.getTotal(),
                customer == null ? null : customer.getCustomersNameEnglish(),
                customer == null ? null : customer.getPanNumber(),
                customer == null ? null : customer.getCustomerNo());
        return toResponse(saved);
    }

    @Transactional
    public CbmsSyncResult sync(String creditNoteNumber, String userId) {
        CreditNote note = repository.findByNumberForUpdate(creditNoteNumber)
                .orElseThrow(() -> new RuntimeException("Credit note not found: " + creditNoteNumber));
        if (note.isSynced()) return new CbmsSyncResult(creditNoteNumber, true, "ALREADY_SYNCED",
                note.getCbmsResponseCode(), "Credit note is already synchronized");
        if (!note.getOriginalInvoice().isSynced()) {
            return new CbmsSyncResult(creditNoteNumber, false, "BLOCKED_INVOICE_SYNC_FAILED", null,
                    "Credit note was not synchronized because its original invoice was not synchronized");
        }
        note.setLastSyncAttempt(LocalDateTime.now());
        repository.saveAndFlush(note);
        try {
            String date = BSDateConverter.convertADToBSString(note.getCreditNoteDate()).replace('-', '.');
            CbmsClient.CbmsResponse response = client.postBillReturn(note.getOriginalInvoice(), note.getCreditNoteNumber(), note.getReason(), date);
            note.setCbmsResponseCode(response.code()); note.setCbmsMessage(response.message()); note.setSynced(response.success());
            note.setCbmsLastError(response.success() ? null : response.message());
            repository.save(note);
            return new CbmsSyncResult(creditNoteNumber, response.success(), response.success() ? "SYNCED" : "SYNC_FAILED",
                    response.code(), response.message());
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            note.setSynced(false); note.setCbmsLastError(message); repository.save(note);
            return new CbmsSyncResult(creditNoteNumber, false, "SYNC_FAILED", "NETWORK_ERROR", message);
        }
    }

    @Transactional(readOnly = true)
    public List<CreditNoteResponse> list() { return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList(); }

    @Transactional(readOnly = true)
    public List<CreditNoteReportResponse> report(String invoiceNumber, LocalDate startDate,
            LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
        return repository.search(invoiceNumber, startDate, endDate).stream()
                .map(this::toReportResponse)
                .toList();
    }

    private CreditNoteReportResponse toReportResponse(CreditNote n) {
        MeterReadingCharge originalInvoice = n.getOriginalInvoice();
        var customer = originalInvoice.getCustomer();
        Vat vat = originalInvoice.getId() == null ? null
                : vatRepository.findByChargeId(originalInvoice.getId()).orElse(null);
        BigDecimal taxableAmount = money(n.getTaxableAmount());
        BigDecimal vatAmount = money(n.getVatAmount());
        BigDecimal vatPercent = vat == null || vat.getVatPercent() == null
                ? deriveVatPercent(taxableAmount, vatAmount)
                : money(vat.getVatPercent());
        String periodLabel = String.format("%02d/%d", originalInvoice.getMonth(), originalInvoice.getYear());
        String customerName = customer == null ? n.getCustomerName() : customer.getCustomersNameEnglish();

        return new CreditNoteReportResponse(
                originalInvoice.getInvoiceNumber(),
                n.getCreditNoteNumber(),
                customer == null ? null : customer.getCustomerNo(),
                customerName,
                customer == null ? null : customer.getAddressEnglish(),
                customer == null ? null : customer.getPanNumber(),
                periodLabel,
                originalInvoice.getConsumptionUnits(),
                taxableAmount,
                vatPercent,
                vatAmount,
                money(originalInvoice.getAmount()),
                invoiceDate(originalInvoice),
                bsDate(n.getCreditNoteDate()),
                ChargeDescriptionFormatter.format(originalInvoice),
                n.getReason());
    }

    private CreditNoteResponse toResponse(CreditNote n) {
        MeterReadingCharge originalInvoice = n.getOriginalInvoice();
        var customer = originalInvoice.getCustomer();
        Vat vat = originalInvoice.getId() == null ? null
                : vatRepository.findByChargeId(originalInvoice.getId()).orElse(null);
        BigDecimal taxableReturn = money(n.getTaxableAmount());
        BigDecimal tax = money(n.getVatAmount());
        BigDecimal totalReturn = money(n.getTotal());
        BigDecimal localTaxExemptReturnValue = totalReturn.subtract(taxableReturn).subtract(tax).max(BigDecimal.ZERO);
        BigDecimal vatPercent = vat == null || vat.getVatPercent() == null
                ? deriveVatPercent(taxableReturn, tax)
                : money(vat.getVatPercent());
        String customerName = customer == null ? n.getCustomerName() : customer.getCustomersNameEnglish();
        String invoiceDate = invoiceDate(originalInvoice);
        return new CreditNoteResponse(localTaxExemptReturnValue, taxableReturn,
                money(originalInvoice.getAmount()), tax, originalInvoice.getInvoiceNumber(),
                n.getCreditNoteNumber(), customerName, customer == null ? null : customer.getPanNumber(),
                bsDate(n.getCreditNoteDate()), invoiceDate,
                n.getReason(), customer == null ? null : customer.getCustomerNo(),
                customer == null ? null : customer.getAddressEnglish(),
                String.format("%02d/%d", originalInvoice.getMonth(), originalInvoice.getYear()),
                ChargeDescriptionFormatter.format(originalInvoice),
                originalInvoice.getConsumptionUnits(), "unit", totalReturn,
                vatPercent, n.isSynced(), n.isExported());
    }

    private BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2) : value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal deriveVatPercent(BigDecimal taxable, BigDecimal tax) {
        return taxable.signum() == 0 ? BigDecimal.ZERO.setScale(2)
                : tax.multiply(BigDecimal.valueOf(100)).divide(taxable, 2, RoundingMode.HALF_UP);
    }

    private String invoiceDate(MeterReadingCharge invoice) {
        if (invoice.getUploadDate() != null) {
            try {
                return BSDateConverter.convertADToBSString(invoice.getUploadDate().toLocalDate()).replace('.', '-');
            } catch (RuntimeException ignored) {
                // Older records can predate the converter's supported range.
            }
        }
        return String.format("%04d-%02d-01", invoice.getYear(), invoice.getMonth());
    }

    private String bsDate(LocalDate date) {
        if (date == null) return null;
        try {
            return BSDateConverter.convertADToBSString(date).replace('.', '-');
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private String synchronizationStatus(boolean synced, String lastError) {
        if (synced) return "SYNCED";
        return lastError == null ? "PENDING" : "SYNC_FAILED";
    }
}

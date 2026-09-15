package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.model.CreditNote;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CreditNoteService {
    private final CreditNoteRepository repository;
    private final VatRepository vatRepository;
    private final CbmsClient client;
    private final AuditTrailService audit;

    public CreditNoteService(CreditNoteRepository repository, VatRepository vatRepository,
            CbmsClient client, AuditTrailService audit) {
        this.repository = repository;
        this.vatRepository = vatRepository;
        this.client = client;
        this.audit = audit;
    }

    @Transactional
    public CreditNoteResponse createForCancellation(MeterReadingCharge invoice, String userId) {
        return repository.findFirstByOriginalInvoiceIdOrderByCreatedAtDesc(invoice.getId())
                .map(this::toResponse)
                .orElseGet(() -> createForInvoice(invoice, userId));
    }

    private CreditNoteResponse createForInvoice(MeterReadingCharge invoice, String userId) {
        if (!invoice.isSynced() && !invoice.isExported()) {
            audit.recordFailure("INVOICE", invoice.getId(), "CREDIT_NOTE_CREATION_BLOCKED", userId,
                    invoice.getInvoiceNumber(), "Credit note is only available after sync or export", null);
            throw new IllegalStateException("Credit note is available only after the invoice is synchronized or exported");
        }
        Vat vat = vatRepository.findByChargeId(invoice.getId()).orElse(null);
        CreditNote note = new CreditNote();
        note.setCreditNoteNumber("CN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        note.setOriginalInvoice(invoice);
        note.setCreditNoteDate(LocalDate.now());
        note.setReason("Meter reading mismatch");
        note.setCustomerName(invoice.getCustomer().getCustomersNameEnglish());
        note.setTaxableAmount(vat == null ? BigDecimal.ZERO : money(vat.getTaxableAmount()));
        note.setVatAmount(vat == null ? BigDecimal.ZERO : money(vat.getVatAmount()));
        note.setTotal(money(invoice.getAmount()));
        note.setCreatedBy(userId);
        note.setSynced(false);
        CreditNote saved = repository.save(note);
        audit.record("CREDIT_NOTE", saved.getId(), "CREDIT_NOTE_CREATED", userId,
                invoice.getInvoiceNumber(), true, null, saved.getCreditNoteNumber(), null);
        return toResponse(saved);
    }

    @Transactional
    public CbmsSyncResult sync(String creditNoteNumber, String userId) {
        CreditNote note = repository.findByNumberForUpdate(creditNoteNumber)
                .orElseThrow(() -> new RuntimeException("Credit note not found: " + creditNoteNumber));
        if (note.isSynced()) return new CbmsSyncResult(creditNoteNumber, true, "ALREADY_SYNCED",
                note.getCbmsResponseCode(), "Credit note is already synchronized");
        if (!note.getOriginalInvoice().isSynced()) {
            audit.recordFailure("CREDIT_NOTE", note.getId(), "CREDIT_NOTE_SYNC_BLOCKED", userId,
                    note.getOriginalInvoice().getInvoiceNumber(),
                    "Credit note CBMS synchronization requires its original invoice to be synchronized", null);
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
            audit.record("CREDIT_NOTE", note.getId(), response.success() ? "CREDIT_NOTE_SYNCED" : "CREDIT_NOTE_SYNC_FAILED",
                    userId, note.getOriginalInvoice().getInvoiceNumber(), response.success(), null, null, response.code());
            return new CbmsSyncResult(creditNoteNumber, response.success(), response.success() ? "SYNCED" : "SYNC_FAILED",
                    response.code(), response.message());
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            note.setSynced(false); note.setCbmsLastError(message); repository.save(note);
            audit.recordFailure("CREDIT_NOTE", note.getId(), "CREDIT_NOTE_SYNC_FAILED", userId,
                    note.getOriginalInvoice().getInvoiceNumber(), message, null);
            return new CbmsSyncResult(creditNoteNumber, false, "SYNC_FAILED", "NETWORK_ERROR", message);
        }
    }

    @Transactional(readOnly = true)
    public List<CreditNoteResponse> list() { return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList(); }

    @Transactional(readOnly = true)
    public Page<CreditNoteResponse> report(String invoiceNumber, Pageable pageable) {
        return report(invoiceNumber, null, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<CreditNoteResponse> report(String invoiceNumber, LocalDate startDate,
            LocalDate endDate, Pageable pageable) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
        return repository.search(invoiceNumber, startDate, endDate, pageable).map(this::toResponse);
    }

    private CreditNoteResponse toResponse(CreditNote n) {
        MeterReadingCharge originalInvoice = n.getOriginalInvoice();
        BigDecimal taxableReturn = money(n.getTaxableAmount());
        BigDecimal tax = money(n.getVatAmount());
        BigDecimal totalReturn = money(n.getTotal());
        BigDecimal localTaxExemptReturnValue = totalReturn.subtract(taxableReturn).subtract(tax).max(BigDecimal.ZERO);
        return new CreditNoteResponse(localTaxExemptReturnValue, taxableReturn,
                money(originalInvoice.getAmount()), tax, originalInvoice.getInvoiceNumber(),
                n.getCreditNoteNumber(), originalInvoice.getCustomer().getCustomersNameEnglish(),
                originalInvoice.getCustomer().getPanNumber(), n.getCreditNoteDate());
    }
    private BigDecimal money(BigDecimal value) { return value == null ? BigDecimal.ZERO.setScale(2) : value.setScale(2); }
}

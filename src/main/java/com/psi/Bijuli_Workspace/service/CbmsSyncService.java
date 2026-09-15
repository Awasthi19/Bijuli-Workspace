package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.dto.InvoiceSyncStatusDTO;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CbmsSyncService {
    private final MeterReadingChargeRepository invoiceRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final CreditNoteService creditNoteService;
    private final VatRepository vatRepository;
    private final CbmsClient client;
    private final AuditTrailService audit;

    public CbmsSyncService(MeterReadingChargeRepository invoiceRepository, CreditNoteRepository creditNoteRepository,
            CreditNoteService creditNoteService, VatRepository vatRepository,
            CbmsClient client, AuditTrailService audit) {
        this.invoiceRepository = invoiceRepository;
        this.creditNoteRepository = creditNoteRepository;
        this.creditNoteService = creditNoteService;
        this.vatRepository = vatRepository;
        this.client = client;
        this.audit = audit;
    }

    @Transactional
    public CbmsSyncResult syncInvoice(String invoiceNumber, String userId) {
        MeterReadingCharge charge = invoiceRepository.findByInvoiceNumberForUpdate(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + invoiceNumber));
        if (charge.isInvoiceCancelled()) {
            throw new IllegalStateException("Invoice-cancelled invoices cannot be synchronized");
        }
        if (charge.isSynced()) {
            return new CbmsSyncResult(invoiceNumber, true, "ALREADY_SYNCED", charge.getCbmsResponseCode(),
                    "Invoice is already synchronized");
        }

        charge.setLastSyncAttempt(LocalDateTime.now());
        invoiceRepository.saveAndFlush(charge);
        audit.record("INVOICE", charge.getId(), "CBMS_SYNC_STARTED", userId, invoiceNumber, true,
                null, null, null);
        try {
            CbmsClient.CbmsResponse response = client.postBill(charge);
            charge.setCbmsResponseCode(response.code());
            charge.setCbmsMessage(response.message());
            charge.setSynced(response.success());
            charge.setSyncedDate(response.success() ? LocalDateTime.now() : null);
            charge.setCbmsLastError(response.success() ? null : response.message());
            invoiceRepository.save(charge);
            if (response.success()) {
                audit.record("INVOICE", charge.getId(), "CBMS_SYNC_SUCCEEDED", userId, invoiceNumber, true,
                        null, null, response.code());
                return new CbmsSyncResult(invoiceNumber, true, "SYNCED", response.code(), response.message());
            }
            audit.recordFailure("INVOICE", charge.getId(), "CBMS_SYNC_FAILED", userId, invoiceNumber,
                    response.message(), response.code());
            return new CbmsSyncResult(invoiceNumber, false, "SYNC_FAILED", response.code(), response.message());
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
            charge.setSynced(false);
            charge.setCbmsLastError(message.substring(0, Math.min(2000, message.length())));
            invoiceRepository.save(charge);
            audit.recordFailure("INVOICE", charge.getId(), "CBMS_SYNC_FAILED", userId, invoiceNumber, message, null);
            return new CbmsSyncResult(invoiceNumber, false, "SYNC_FAILED", "NETWORK_ERROR", message);
        }
    }

    public List<CbmsSyncResult> syncAllInvoices(String userId) {
        return invoiceRepository.findByInvoiceNumberIsNotNullAndInvoiceCancelledFalseOrderByUploadDateAsc().stream()
                .filter(invoice -> !invoice.isSynced())
                .map(invoice -> syncInvoice(invoice.getInvoiceNumber(), userId))
                .toList();
    }

    @Transactional
    public List<CbmsSyncResult> syncAllCreditNotes(String userId) {
        return creditNoteRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(note -> !note.isSynced())
                .map(note -> creditNoteService.sync(note.getCreditNoteNumber(), userId))
                .toList();
    }

    @Transactional
    public List<CbmsSyncResult> syncAll(String userId) {
        List<CbmsSyncResult> results = new java.util.ArrayList<>(syncAllInvoices(userId));
        results.addAll(syncAllCreditNotes(userId));
        return results;
    }

    @Transactional(readOnly = true)
    public List<InvoiceSyncStatusDTO> statuses(Boolean synced, Boolean exported, String status) {
        return invoiceRepository.findByInvoiceNumberIsNotNullAndInvoiceCancelledFalseOrderByUploadDateAsc().stream()
                .map(this::toStatus)
                .filter(item -> synced == null || item.synced() == synced)
                .filter(item -> exported == null || item.exported() == exported)
                .filter(item -> status == null || status.isBlank() || item.status().equalsIgnoreCase(status))
                .toList();
    }

    private InvoiceSyncStatusDTO toStatus(MeterReadingCharge charge) {
        Vat vat = vatRepository.findByChargeId(charge.getId()).orElse(null);
        BigDecimal taxable = vat == null ? BigDecimal.ZERO : vat.getTaxableAmount();
        BigDecimal vatAmount = vat == null ? BigDecimal.ZERO : vat.getVatAmount();
        String status = charge.isSynced() ? (charge.isExported() ? "COMPLETE" : "SYNCED")
                : charge.getCbmsLastError() != null ? "SYNC_FAILED" : charge.isExported() ? "EXPORTED_UNSYNCED" : "PENDING";
        LocalDate date = charge.getUploadDate() == null ? null : charge.getUploadDate().toLocalDate();
        String customer = charge.getCustomer() == null ? null : charge.getCustomer().getCustomersNameEnglish();
        return new InvoiceSyncStatusDTO(charge.getInvoiceNumber(), date, customer, taxable, vatAmount,
                charge.getAmount(), charge.isSynced(), charge.isExported(), charge.getLastSyncAttempt(), status,
                charge.getCbmsResponseCode(),
                charge.getCbmsLastError() == null ? charge.getCbmsMessage() : charge.getCbmsLastError());
    }
}

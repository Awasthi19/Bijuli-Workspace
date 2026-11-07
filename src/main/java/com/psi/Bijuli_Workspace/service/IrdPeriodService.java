package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.dto.ird.IrdExportResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPeriodListDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdPeriodReportDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdPeriodSummaryDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdSalesReturnRowDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdSalesRowDTO;
import com.psi.Bijuli_Workspace.dto.ird.IrdSubmissionResponse;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.model.CreditNote;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class IrdPeriodService {
    public enum SyncScope {
        INVOICES, CREDIT_NOTES, BOTH
    }

    public record SyncProgress(int processed, int total, int successful, int failed, String currentItem) {
    }

    private static final String[] BS_MONTHS = {
            "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
            "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
    };

    private final MeterReadingChargeRepository invoiceRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final VatRepository vatRepository;
    private final BranchRepository branchRepository;
    private final CbmsSyncService cbmsSyncService;
    private final CreditNoteService creditNoteService;

    public IrdPeriodService(MeterReadingChargeRepository invoiceRepository,
            CreditNoteRepository creditNoteRepository, VatRepository vatRepository,
            BranchRepository branchRepository, CbmsSyncService cbmsSyncService,
            CreditNoteService creditNoteService) {
        this.invoiceRepository = invoiceRepository;
        this.creditNoteRepository = creditNoteRepository;
        this.vatRepository = vatRepository;
        this.branchRepository = branchRepository;
        this.cbmsSyncService = cbmsSyncService;
        this.creditNoteService = creditNoteService;
    }

    @Transactional(readOnly = true)
    public List<IrdPeriodListDTO> listPeriods(String fiscalYear) {
        int fiscalYearStart = parseFiscalYearStart(fiscalYear);
        validateFiscalYear(fiscalYearStart);
        List<IrdPeriodListDTO> result = new ArrayList<>();
        for (int month = 4; month <= 12; month++) {
            result.add(listItem(summary(fiscalYearStart, month)));
        }
        for (int month = 1; month <= 3; month++) {
            result.add(listItem(summary(fiscalYearStart + 1, month)));
        }
        return result;
    }

    private IrdPeriodListDTO listItem(IrdPeriodSummaryDTO summary) {
        return new IrdPeriodListDTO(summary.bsYear(), summary.bsMonth(), summary.monthName(),
                summary.branchName(), summary.branchPan(), summary.overallSubmissionStatus(),
                summary.periodExportStatus());
    }

    @Transactional(readOnly = true)
    public IrdPeriodReportDTO report(int bsYear, int bsMonth) {
        validatePeriod(bsYear, bsMonth);
        List<MeterReadingCharge> invoices = invoices(bsYear, bsMonth);
        List<CreditNote> creditNotes = creditNotes(bsYear, bsMonth);
        return new IrdPeriodReportDTO(listItem(summary(invoices, creditNotes, bsYear, bsMonth)),
                salesRows(invoices), salesReturnRows(creditNotes));
    }

    public void validateSyncPeriod(int bsYear, int bsMonth) {
        validatePeriod(bsYear, bsMonth);
    }

    @Transactional
    public IrdSubmissionResponse sync(int bsYear, int bsMonth, String userId, SyncScope scope) {
        return sync(bsYear, bsMonth, userId, scope, progress -> {
        });
    }

    @Transactional
    public IrdSubmissionResponse sync(int bsYear, int bsMonth, String userId, SyncScope scope,
            Consumer<SyncProgress> progressConsumer) {
        validatePeriod(bsYear, bsMonth);
        List<MeterReadingCharge> invoices = invoices(bsYear, bsMonth);
        List<CreditNote> creditNotes = creditNotes(bsYear, bsMonth);
        List<CbmsSyncResult> invoiceResults = new ArrayList<>();
        Map<String, CbmsSyncResult> invoiceResultsByNumber = new HashMap<>();
        int total = (scope == SyncScope.INVOICES || scope == SyncScope.BOTH ? invoices.size() : 0)
                + (scope == SyncScope.CREDIT_NOTES || scope == SyncScope.BOTH ? creditNotes.size() : 0);
        int processed = 0;
        int successful = 0;
        int failed = 0;
        progressConsumer.accept(new SyncProgress(0, total, 0, 0, null));

        if (scope == SyncScope.INVOICES || scope == SyncScope.BOTH) {
            for (MeterReadingCharge invoice : invoices) {
                CbmsSyncResult result = safelySyncInvoice(invoice, userId);
                invoiceResults.add(result);
                invoiceResultsByNumber.put(invoice.getInvoiceNumber(), result);
                processed++;
                if (result.synced()) successful++; else failed++;
                progressConsumer.accept(new SyncProgress(processed, total, successful, failed,
                        invoice.getInvoiceNumber()));
            }
        }

        List<CbmsSyncResult> creditNoteResults = new ArrayList<>();
        if (scope == SyncScope.CREDIT_NOTES || scope == SyncScope.BOTH) {
            for (CreditNote creditNote : creditNotes) {
                String invoiceNumber = creditNote.getOriginalInvoice().getInvoiceNumber();
                CbmsSyncResult invoiceResult = invoiceResultsByNumber.get(invoiceNumber);
                if ((invoiceResult != null && !invoiceResult.synced())
                        || (invoiceResult == null && !creditNote.getOriginalInvoice().isSynced())) {
                    creditNoteResults.add(new CbmsSyncResult(
                            creditNote.getCreditNoteNumber(), false, "BLOCKED_INVOICE_SYNC_FAILED", null,
                            "Credit note was not synchronized because its original invoice was not synchronized"));
                    processed++;
                    failed++;
                    progressConsumer.accept(new SyncProgress(processed, total, successful, failed,
                            creditNote.getCreditNoteNumber()));
                    continue;
                }
                CbmsSyncResult result = safelySyncCreditNote(creditNote, userId);
                creditNoteResults.add(result);
                processed++;
                if (result.synced()) successful++; else failed++;
                progressConsumer.accept(new SyncProgress(processed, total, successful, failed,
                        creditNote.getCreditNoteNumber()));
            }
        }

        IrdPeriodSummaryDTO summary = summary(bsYear, bsMonth);
        return new IrdSubmissionResponse(listItem(summary), invoiceResults, creditNoteResults);
    }

    @Transactional
    public IrdExportResponse markExported(int bsYear, int bsMonth, String userId) {
        validatePeriod(bsYear, bsMonth);
        validateExportDate(bsYear, bsMonth);

        boolean firstExport = false;
        LocalDateTime exportedAt = LocalDateTime.now();
        for (MeterReadingCharge invoice : invoices(bsYear, bsMonth)) {
            if (!invoice.isExported()) {
                invoice.setExported(true);
                invoice.setExportedDate(exportedAt);
                invoiceRepository.save(invoice);
                firstExport = true;
            }
        }
        for (CreditNote creditNote : creditNotes(bsYear, bsMonth)) {
            if (!creditNote.isExported()) {
                creditNote.setExported(true);
                creditNote.setExportedDate(exportedAt);
                creditNoteRepository.save(creditNote);
                firstExport = true;
            }
        }
        return new IrdExportResponse(true,
                firstExport ? "Period exported successfully" : "Period was already exported",
                firstExport, null);
    }

    @Transactional(readOnly = true)
    public IrdExportResponse download(int bsYear, int bsMonth) {
        validatePeriod(bsYear, bsMonth);
        IrdPeriodReportDTO period = report(bsYear, bsMonth);
        if (!isExported(period)) {
            throw new IllegalStateException("Export the period before downloading it");
        }
        return new IrdExportResponse(true, "Period export is ready for download", false, period);
    }

    private boolean isExported(IrdPeriodReportDTO period) {
        return (period.sales().isEmpty() && period.salesReturns().isEmpty())
                || "EXPORTED".equals(period.summary().periodExportStatus());
    }

    private void validateExportDate(int bsYear, int bsMonth) {

        if (true) {
            return;
        }
        int nextYear = bsMonth == 12 ? bsYear + 1 : bsYear;
        int nextMonth = bsMonth == 12 ? 1 : bsMonth + 1;
        java.time.LocalDate nextPeriodStart = BSDateConverter.convertToAD(nextYear, nextMonth, 1);
        if (java.time.LocalDate.now(ZoneId.of("Asia/Kathmandu")).isBefore(nextPeriodStart)) {
            throw new IllegalStateException("This period can be exported only from BS "
                    + nextYear + "." + String.format("%02d", nextMonth) + ".01");
        }
    }

    private IrdPeriodSummaryDTO summary(int bsYear, int bsMonth) {
        return summary(invoices(bsYear, bsMonth), creditNotes(bsYear, bsMonth), bsYear, bsMonth);
    }

    private IrdPeriodSummaryDTO summary(List<MeterReadingCharge> invoices, List<CreditNote> creditNotes,
            int bsYear, int bsMonth) {
        int syncedInvoices = (int) invoices.stream().filter(MeterReadingCharge::isSynced).count();
        int exportedInvoices = (int) invoices.stream().filter(MeterReadingCharge::isExported).count();
        int syncedCreditNotes = (int) creditNotes.stream().filter(CreditNote::isSynced).count();
        int exportedCreditNotes = (int) creditNotes.stream().filter(CreditNote::isExported).count();
        String invoiceStatus = submissionStatus(invoices.size(), syncedInvoices);
        String creditNoteStatus = submissionStatus(creditNotes.size(), syncedCreditNotes);
        String exportStatus = exportStatus(invoices.size(), exportedInvoices);
        String returnExportStatus = exportStatus(creditNotes.size(), exportedCreditNotes);
        String periodExportStatus = periodExportStatus(invoices.size() + creditNotes.size(),
                exportedInvoices + exportedCreditNotes);
        String overall = combineSubmissionStatus(invoiceStatus, creditNoteStatus);
        Branch branch = branchRepository.findTopByOrderByIdAsc().orElse(null);
        return new IrdPeriodSummaryDTO(bsYear, bsMonth, monthName(bsMonth),
                branch == null ? null : branch.getName(),
                branch == null ? null : branch.getPanNumber(),
                invoiceStatus, invoices.size(), syncedInvoices, exportedInvoices,
                creditNoteStatus, creditNotes.size(), syncedCreditNotes, exportedCreditNotes,
                overall, exportStatus, returnExportStatus, periodExportStatus,
                "EXPORTED".equals(periodExportStatus));
    }

    private List<MeterReadingCharge> invoices(int bsYear, int bsMonth) {
        return invoiceRepository
                .findByYearAndMonthAndInvoiceNumberIsNotNullAndInvoiceCancelledFalseOrderByUploadDateAsc(bsYear,
                        bsMonth);
    }

    private List<CreditNote> creditNotes(int bsYear, int bsMonth) {
        return creditNoteRepository.findByOriginalInvoicePeriod(bsYear, bsMonth);
    }

    private List<IrdSalesRowDTO> salesRows(List<MeterReadingCharge> invoices) {
        if (invoices.isEmpty())
            return Collections.emptyList();
        List<Long> ids = invoices.stream().map(MeterReadingCharge::getId).toList();
        Map<Long, Vat> vats = new HashMap<>();
        for (Vat vat : vatRepository.findByChargeIds(ids))
            vats.put(vat.getCharge().getId(), vat);
        return invoices.stream().map(invoice -> {
            Vat vat = vats.get(invoice.getId());
            BigDecimal taxable = vat == null ? zero() : money(vat.getTaxableAmount());
            BigDecimal vatAmount = vat == null ? zero() : money(vat.getVatAmount());
            BigDecimal vatPercent = vat == null ? zero() : money(vat.getVatPercent());
            return new IrdSalesRowDTO(invoiceDate(invoice), invoice.getInvoiceNumber(),
                    customerName(invoice), customerPan(invoice),
                    money(invoice.getAmount()).subtract(taxable).subtract(vatAmount).max(zero()),
                    taxable, vatAmount, money(invoice.getAmount()), invoice.getYear(), invoice.getMonth(),
                    invoice.isSynced(), invoice.getSyncedDate(), chargeDescription(invoice),
                    invoice.getConsumptionUnits(), vatPercent);
        }).toList();
    }

    private String chargeDescription(MeterReadingCharge invoice) {
        return "Electricity Supply: " + invoice.getMonth() + "/" + invoice.getYear()
                + " [" + invoice.getConsumptionUnits() + " units]";
    }

    private List<IrdSalesReturnRowDTO> salesReturnRows(List<CreditNote> creditNotes) {
        return creditNotes.stream().map(note -> {
            MeterReadingCharge invoice = note.getOriginalInvoice();
            BigDecimal taxable = money(note.getTaxableAmount());
            BigDecimal tax = money(note.getVatAmount());
            BigDecimal total = money(note.getTotal());
            return new IrdSalesReturnRowDTO(invoiceDate(invoice), invoice.getInvoiceNumber(),
                    note.getCreditNoteNumber(), customerName(invoice), customerPan(invoice),
                    "Electricity Consumption - " + String.format("%02d/%d", invoice.getMonth(), invoice.getYear()),
                    invoice.getConsumptionUnits(), "unit", taxable, tax, total,
                    total.subtract(taxable).subtract(tax).max(zero()), taxable,
                    money(invoice.getAmount()), invoice.getYear(), invoice.getMonth(),
                    note.isSynced(), note.getLastSyncAttempt());
        }).toList();
    }

    private CbmsSyncResult safelySyncInvoice(MeterReadingCharge invoice, String userId) {
        try {
            return cbmsSyncService.syncInvoice(invoice.getInvoiceNumber(), userId);
        } catch (RuntimeException ex) {
            return failed(invoice.getInvoiceNumber(), ex);
        }
    }

    private CbmsSyncResult safelySyncCreditNote(CreditNote creditNote, String userId) {
        try {
            return creditNoteService.sync(creditNote.getCreditNoteNumber(), userId);
        } catch (RuntimeException ex) {
            return failed(creditNote.getCreditNoteNumber(), ex);
        }
    }

    private CbmsSyncResult failed(String number, RuntimeException ex) {
        String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        return new CbmsSyncResult(number, false, "SYNC_FAILED", null, message);
    }

    private String invoiceDate(MeterReadingCharge invoice) {
        if (invoice.getUploadDate() != null) {
            try {
                return BSDateConverter.convertADToBSString(invoice.getUploadDate().toLocalDate()).replace('-', '.');
            } catch (RuntimeException ignored) {
                // Fall through to the billing period when an old date is outside the converter
                // range.
            }
        }
        return String.format("%04d.%02d.01", invoice.getYear(), invoice.getMonth());
    }

    private String customerName(MeterReadingCharge invoice) {
        return invoice.getCustomer() == null ? null : invoice.getCustomer().getCustomersNameEnglish();
    }

    private String customerPan(MeterReadingCharge invoice) {
        return invoice.getCustomer() == null ? null : invoice.getCustomer().getPanNumber();
    }

    private void validateYear(int bsYear) {
        if (bsYear < 2000 || bsYear > 2200)
            throw new IllegalArgumentException("Invalid BS year");
    }

    private void validateFiscalYear(int fiscalYear) {
        validateYear(fiscalYear);
        validatePeriod(fiscalYear, 4);
        validatePeriod(fiscalYear + 1, 3);
    }

    private int parseFiscalYearStart(String fiscalYear) {
        if (fiscalYear == null || !fiscalYear.matches("\\d{4}/\\d{4}")) {
            throw new IllegalArgumentException("fiscalYear must use the format YYYY/YYYY, for example 2083/2084");
        }
        String[] years = fiscalYear.split("/");
        int start = Integer.parseInt(years[0]);
        int end = Integer.parseInt(years[1]);
        if (end != start + 1) {
            throw new IllegalArgumentException("fiscalYear must contain consecutive BS years, for example 2083/2084");
        }
        return start;
    }

    private void validatePeriod(int bsYear, int bsMonth) {
        validateYear(bsYear);
        if (bsMonth < 1 || bsMonth > 12)
            throw new IllegalArgumentException("BS month must be between 1 and 12");
        BSDateConverter.convertToAD(bsYear, bsMonth, 1);
    }

    private String monthName(int month) {
        return BS_MONTHS[month - 1];
    }

    private String submissionStatus(int total, int synced) {
        if (total == 0)
            return "EMPTY";
        if (synced == total)
            return "SUBMITTED";
        if (synced == 0)
            return "PENDING";
        return "PARTIAL";
    }

    private String exportStatus(int total, int exported) {
        if (total == 0)
            return "EMPTY";
        if (exported == total)
            return "EXPORTED";
        if (exported == 0)
            return "NOT_EXPORTED";
        return "PARTIAL";
    }

    private String periodExportStatus(int total, int exported) {
        if (total == 0)
            return "EMPTY";
        if (exported == total)
            return "EXPORTED";
        if (exported == 0)
            return "NOT_EXPORTED";
        return "PARTIAL";
    }

    private String combineSubmissionStatus(String invoiceStatus, String creditNoteStatus) {
        if ("EMPTY".equals(invoiceStatus) && "EMPTY".equals(creditNoteStatus))
            return "EMPTY";
        boolean invoicesDone = "EMPTY".equals(invoiceStatus) || "SUBMITTED".equals(invoiceStatus);
        boolean creditNotesDone = "EMPTY".equals(creditNoteStatus) || "SUBMITTED".equals(creditNoteStatus);
        if (invoicesDone && creditNotesDone)
            return "SUBMITTED";
        if ("PARTIAL".equals(invoiceStatus) || "PARTIAL".equals(creditNoteStatus))
            return "PARTIAL";
        return "PENDING";
    }

    private BigDecimal zero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal amount) {
        return amount == null ? zero() : amount.setScale(2, RoundingMode.HALF_UP);
    }
}

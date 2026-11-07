package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesRegisterExportService {
    private final VatRepository vatRepository;
    private final MeterReadingChargeRepository invoiceRepository;
    private final CbmsSyncService syncService;

    public SalesRegisterExportService(VatRepository vatRepository, MeterReadingChargeRepository invoiceRepository,
            CbmsSyncService syncService) {
        this.vatRepository = vatRepository; this.invoiceRepository = invoiceRepository;
        this.syncService = syncService;
    }

    @Transactional
    public ExportedRegister export(LocalDate startDate, LocalDate endDate, String userId) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Valid startDate and endDate are required");
        }
        List<Vat> vats = vatRepository.findIssuedInvoiceVats(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        List<CbmsSyncResult> syncResults = new ArrayList<>();
        try {
            for (Vat vat : vats) {
                MeterReadingCharge invoice = vat.getCharge();
                syncResults.add(syncService.syncInvoice(invoice.getInvoiceNumber(), userId));
            }
            byte[] csv = csv(vats);
            int exported = 0;
            for (Vat vat : vats) {
                MeterReadingCharge invoice = vat.getCharge();
                invoice.setExported(true);
                invoice.setExportedDate(java.time.LocalDateTime.now());
                invoiceRepository.save(invoice);
                exported++;
            }
            long synced = syncResults.stream().filter(CbmsSyncResult::synced).count();
            return new ExportedRegister(csv, vats.size(), (int) synced, vats.size() - (int) synced);
        } catch (Exception e) {
            throw e;
        }
    }

    private byte[] csv(List<Vat> vats) {
        StringBuilder out = new StringBuilder();
        out.append("invoice_number,invoice_date,customer_no,customer_name,buyer_pan,taxable_amount,vat,vat_exempt_amount,total,is_synced,is_exported\n");
        for (Vat vat : vats) {
            MeterReadingCharge c = vat.getCharge();
            out.append(row(c.getInvoiceNumber())).append(',')
                    .append(row(c.getUploadDate() == null ? "" : c.getUploadDate().toLocalDate().toString())).append(',')
                    .append(row(c.getCustomer().getCustomerNo())).append(',')
                    .append(row(c.getCustomer().getCustomersNameEnglish())).append(',')
                    .append(row(c.getCustomer().getPanNumber())).append(',')
                    .append(vat.getTaxableAmount()).append(',').append(vat.getVatAmount()).append(',')
                    .append(c.getAmount().subtract(vat.getTaxableAmount()).subtract(vat.getVatAmount()).max(java.math.BigDecimal.ZERO)).append(',')
                    .append(c.getAmount()).append(',').append(c.isSynced()).append(',').append(c.isExported()).append('\n');
        }
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }
    private String row(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public record ExportedRegister(byte[] content, int invoiceCount, int syncedCount, int failedSyncCount) { }
}

package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.service.AuditTrailService;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class TaxInvoiceService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private VatRepository vatRepository;

    @Autowired
    private AuditTrailService auditTrailService;

    public TaxInvoiceDTO getTaxInvoice(String invoiceNumber) {
        MeterReadingCharge charge = meterReadingChargeRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("No invoice found for invoice number: " + invoiceNumber));

        Vat vat = vatRepository.findByChargeId(charge.getId())
                .orElseThrow(() -> new RuntimeException("No VAT record for invoice: " + invoiceNumber));

        TaxInvoiceDTO dto = new TaxInvoiceDTO();
        dto.setInvoiceNumber(charge.getInvoiceNumber());
        dto.setPeriodLabel(charge.getMonth() + "/" + charge.getYear());
        dto.setConsumptionUnits(charge.getConsumptionUnits());

        if (charge.getUploadDate() != null) {
            dto.setInvoiceDate(toBs(charge.getUploadDate()));
        }

        dto.setChargeDescription("Electricity Supply: " + charge.getMonth() + "/" + charge.getYear()
                + " [" + charge.getConsumptionUnits() + " units]");

        Customer customer = charge.getCustomer();
        if (customer != null) {
            dto.setCustomerNo(customer.getCustomerNo());
            dto.setCustomerName(customer.getCustomersNameEnglish());
            dto.setCustomerAddress(customer.getAddressEnglish());
            dto.setCustomerPanNumber(customer.getPanNumber());
        }

        dto.setTaxableAmount(vat.getTaxableAmount().setScale(2, RoundingMode.HALF_UP));
        dto.setVatPercent(vat.getVatPercent().setScale(2, RoundingMode.HALF_UP));
        dto.setVatAmount(vat.getVatAmount().setScale(2, RoundingMode.HALF_UP));
        dto.setInvoiceTotal(charge.getAmount().setScale(2, RoundingMode.HALF_UP));

        dto.setPrintCount(charge.getPrintCount());
        dto.setCopyLabel(copyLabelFor(charge.getPrintCount()));
        dto.setSynced(charge.isSynced());
        dto.setExported(charge.isExported());
        dto.setInvoiceCancelled(charge.isInvoiceCancelled());
        dto.setCbmsStatus(charge.isSynced() ? "SYNCED" : charge.getCbmsLastError() == null ? "PENDING" : "SYNC_FAILED");
        dto.setCbmsResponseCode(charge.getCbmsResponseCode());
        dto.setCbmsMessage(charge.getCbmsLastError() == null ? charge.getCbmsMessage() : charge.getCbmsLastError());
        return dto;
    }

    @Transactional
    public TaxInvoiceDTO printTaxInvoice(String invoiceNumber, String username) {
        MeterReadingCharge charge = meterReadingChargeRepository.findByInvoiceNumberForUpdate(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("No invoice found for invoice number: " + invoiceNumber));
        int nextCount = charge.getPrintCount() + 1;
        charge.setPrintCount(nextCount);
        meterReadingChargeRepository.saveAndFlush(charge);

        auditTrailService.record("INVOICE", charge.getId(),
                nextCount == 1 ? "INVOICE_PRINTED" : "INVOICE_REPRINTED",
                username, invoiceNumber, true, null, null,
                "printCount=" + nextCount);
        return getTaxInvoice(invoiceNumber);
    }

    private String toBs(java.time.LocalDateTime dateTime) {
        try {
            BSDate bs = BSDateConverter.convertToBS(dateTime.getYear(), dateTime.getMonthValue(), dateTime.getDayOfMonth());
            return String.format("%04d-%02d-%02d", bs.getBsYear(), bs.getBsMonth(), bs.getBsDay());
        } catch (Exception e) {
            return dateTime.toLocalDate().toString();
        }
    }

    private String copyLabelFor(int printCount) {
        return printCount > 1
                ? "Copy of Original (" + (printCount - 1) + ")"
                : null;
    }
}

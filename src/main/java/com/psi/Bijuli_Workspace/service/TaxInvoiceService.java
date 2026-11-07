package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.CancelledInvoiceResponse;
import com.psi.Bijuli_Workspace.enums.AuditAction;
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

        return toTaxInvoiceDTO(charge, vat);
    }

    @Transactional(readOnly = true)
    public List<CancelledInvoiceResponse> getCancelledInvoices(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }

        LocalDateTime startDateTime = startDate == null ? LocalDateTime.MIN : startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate == null
                ? LocalDateTime.MAX
                : endDate.plusDays(1).atStartOfDay();
        List<MeterReadingCharge> charges = meterReadingChargeRepository
                .findCancelledInvoiceCharges(startDateTime, endDateTime);
        if (charges.isEmpty()) {
            return List.of();
        }

        List<Long> chargeIds = charges.stream().map(MeterReadingCharge::getId).toList();
        Map<Long, Vat> vatsByChargeId = new HashMap<>();
        for (Vat vat : vatRepository.findByChargeIds(chargeIds)) {
            vatsByChargeId.put(vat.getCharge().getId(), vat);
        }
        return charges.stream()
                .map(charge -> toCancelledInvoiceResponse(charge, vatsByChargeId.get(charge.getId())))
                .toList();
    }

    private CancelledInvoiceResponse toCancelledInvoiceResponse(MeterReadingCharge charge, Vat vat) {
        Customer customer = charge.getCustomer();
        BigDecimal taxableAmount = money(vat == null ? null : vat.getTaxableAmount());
        BigDecimal vatPercent = money(vat == null ? null : vat.getVatPercent());
        BigDecimal vatAmount = money(vat == null ? null : vat.getVatAmount());
        String periodLabel = charge.getMonth() + "/" + charge.getYear();

        return new CancelledInvoiceResponse(
                charge.getInvoiceNumber(),
                customer == null ? null : customer.getCustomerNo(),
                customer == null ? null : customer.getCustomersNameEnglish(),
                customer == null ? null : customer.getAddressEnglish(),
                customer == null ? null : customer.getPanNumber(),
                periodLabel,
                charge.getConsumptionUnits(),
                taxableAmount,
                vatPercent,
                vatAmount,
                money(charge.getAmount()),
                toBs(charge.getUploadDate()),
                "Electricity Supply: " + periodLabel + " [" + charge.getConsumptionUnits() + " units]",
                charge.isInvoiceCancelled(),
                toBs(charge.getCancelledDate()),
                "Meter reading mismatch");
    }

    private TaxInvoiceDTO toTaxInvoiceDTO(MeterReadingCharge charge, Vat vat) {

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

        dto.setTaxableAmount(money(vat == null ? null : vat.getTaxableAmount()));
        dto.setVatPercent(money(vat == null ? null : vat.getVatPercent()));
        dto.setVatAmount(money(vat == null ? null : vat.getVatAmount()));
        dto.setInvoiceTotal(money(charge.getAmount()));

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

        Customer customer = charge.getCustomer();
        auditTrailService.record(AuditAction.INVOICE_PRINTED, username, invoiceNumber,
                charge.getAmount(), customer == null ? null : customer.getCustomersNameEnglish(),
                customer == null ? null : customer.getPanNumber(),
                customer == null ? null : customer.getCustomerNo());
        return getTaxInvoice(invoiceNumber);
    }

    private String toBs(java.time.LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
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

    private BigDecimal money(BigDecimal value) {
        return value == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : value.setScale(2, RoundingMode.HALF_UP);
    }
}

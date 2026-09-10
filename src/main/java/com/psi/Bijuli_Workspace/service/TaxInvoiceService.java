package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class TaxInvoiceService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private VatRepository vatRepository;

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

        return dto;
    }

    private String toBs(java.time.LocalDateTime dateTime) {
        try {
            BSDate bs = BSDateConverter.convertToBS(dateTime.getYear(), dateTime.getMonthValue(), dateTime.getDayOfMonth());
            return String.format("%04d-%02d-%02d", bs.getBsYear(), bs.getBsMonth(), bs.getBsDay());
        } catch (Exception e) {
            return dateTime.toLocalDate().toString();
        }
    }
}

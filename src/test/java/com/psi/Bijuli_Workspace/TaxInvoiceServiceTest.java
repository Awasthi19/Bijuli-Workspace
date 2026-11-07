package com.psi.Bijuli_Workspace;

import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.CancelledInvoiceResponse;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.service.AuditTrailService;
import com.psi.Bijuli_Workspace.service.TaxInvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaxInvoiceServiceTest {
    @Mock MeterReadingChargeRepository invoiceRepository;
    @Mock VatRepository vatRepository;
    @Mock AuditTrailService auditTrailService;
    private TaxInvoiceService service;
    private MeterReadingCharge invoice;

    @BeforeEach
    void setUp() {
        service = new TaxInvoiceService();
        // The production service uses field injection; inject its collaborators for this focused unit test.
        set(service, "meterReadingChargeRepository", invoiceRepository);
        set(service, "vatRepository", vatRepository);
        set(service, "auditTrailService", auditTrailService);
        invoice = new MeterReadingCharge();
        invoice.setId(7L); invoice.setInvoiceNumber("INV-001"); invoice.setYear(2083); invoice.setMonth(5);
        invoice.setAmount(new BigDecimal("1130.00")); invoice.setConsumptionUnits(10);
        Vat vat = new Vat(); vat.setVatAmount(new BigDecimal("130")); vat.setVatPercent(new BigDecimal("13"));
        vat.setTaxableAmount(new BigDecimal("1000"));
        lenient().when(invoiceRepository.findByInvoiceNumberForUpdate("INV-001")).thenReturn(Optional.of(invoice));
        lenient().when(invoiceRepository.findByInvoiceNumber("INV-001")).thenReturn(Optional.of(invoice));
        lenient().when(vatRepository.findByChargeId(7L)).thenReturn(Optional.of(vat));
    }

    @Test
    void firstPrintHasNoCopyLabelAndSecondPrintIsNumbered() {
        TaxInvoiceDTO first = service.printTaxInvoice("INV-001", "tester");
        assertEquals(1, first.getPrintCount());
        assertNull(first.getCopyLabel());

        TaxInvoiceDTO second = service.printTaxInvoice("INV-001", "tester");
        assertEquals(2, second.getPrintCount());
        assertEquals("Copy of Original (1)", second.getCopyLabel());

        TaxInvoiceDTO third = service.printTaxInvoice("INV-001", "tester");
        assertEquals(3, third.getPrintCount());
        assertEquals("Copy of Original (2)", third.getCopyLabel());

        verify(invoiceRepository, times(3)).saveAndFlush(invoice);
    }

    @Test
    void cancelledInvoiceReportReturnsFullTaxInvoiceDetailsWithoutChargeId() {
        Customer customer = new Customer();
        customer.setCustomerNo("C-0014");
        customer.setCustomersNameEnglish("Test 13");
        customer.setAddressEnglish("Test Address 13");
        invoice.setCustomer(customer);
        invoice.setConsumptionUnits(445);
        invoice.setAmount(new BigDecimal("4647.50"));
        invoice.setSynced(true);
        invoice.setExported(true);
        invoice.setCbmsResponseCode("200");
        invoice.setCbmsMessage("200");
        invoice.setCancelled(true);
        invoice.setInvoiceCancelled(true);
        invoice.setCancelledDate(LocalDateTime.of(2026, 9, 16, 14, 35, 10));

        Vat vat = new Vat();
        vat.setCharge(invoice);
        vat.setTaxableAmount(new BigDecimal("3950.00"));
        vat.setVatPercent(new BigDecimal("5.00"));
        vat.setVatAmount(new BigDecimal("197.50"));
        when(invoiceRepository.findCancelledInvoiceCharges(any(), any())).thenReturn(List.of(invoice));
        when(vatRepository.findByChargeIds(List.of(7L))).thenReturn(List.of(vat));

        CancelledInvoiceResponse result = service.getCancelledInvoices(LocalDate.of(2026, 8, 17), LocalDate.of(2026, 9, 16))
                .get(0);

        assertEquals("INV-001", result.invoiceNumber());
        assertEquals("C-0014", result.customerNo());
        assertEquals(new BigDecimal("3950.00"), result.taxableAmount());
        assertEquals(new BigDecimal("197.50"), result.vatAmount());
        assertEquals(new BigDecimal("4647.50"), result.invoiceTotal());
        assertTrue(result.invoiceCancelled());
        assertEquals("2083-05-31", result.invoiceCancelledDate());
        assertEquals("Meter reading mismatch", result.reason());
        verify(invoiceRepository).findCancelledInvoiceCharges(any(), any());
    }

    private static void set(Object target, String field, Object value) {
        try {
            var f = target.getClass().getDeclaredField(field); f.setAccessible(true); f.set(target, value);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
}

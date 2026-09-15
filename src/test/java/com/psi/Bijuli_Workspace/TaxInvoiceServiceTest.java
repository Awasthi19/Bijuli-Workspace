package com.psi.Bijuli_Workspace;

import com.psi.Bijuli_Workspace.dto.TaxInvoiceDTO;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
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
        when(invoiceRepository.findByInvoiceNumberForUpdate("INV-001")).thenReturn(Optional.of(invoice));
        when(invoiceRepository.findByInvoiceNumber("INV-001")).thenReturn(Optional.of(invoice));
        when(vatRepository.findByChargeId(7L)).thenReturn(Optional.of(vat));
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
        verify(auditTrailService, times(3)).record(any(), any(), any(), any(), any(), eq(true), any(), any(), any());
    }

    private static void set(Object target, String field, Object value) {
        try {
            var f = target.getClass().getDeclaredField(field); f.setAccessible(true); f.set(target, value);
        } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
}

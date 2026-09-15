package com.psi.Bijuli_Workspace;

import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.service.AuditTrailService;
import com.psi.Bijuli_Workspace.service.CbmsClient;
import com.psi.Bijuli_Workspace.service.CbmsSyncService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CbmsSyncServiceTest {
    @Mock MeterReadingChargeRepository invoiceRepository;
    @Mock VatRepository vatRepository;
    @Mock CbmsClient client;
    @Mock AuditTrailService audit;
    @InjectMocks CbmsSyncService service;

    @Test
    void successfulResponseMarksInvoiceSynced() {
        MeterReadingCharge invoice = invoice();
        when(invoiceRepository.findByInvoiceNumberForUpdate("INV-1")).thenReturn(Optional.of(invoice));
        when(client.postBill(invoice)).thenReturn(new CbmsClient.CbmsResponse(true, "200", "200"));

        var result = service.syncInvoice("INV-1", "tester");

        assertTrue(result.synced());
        assertTrue(invoice.isSynced());
        assertNull(invoice.getCbmsLastError());
    }

    @Test
    void failedResponseLeavesInvoiceUnsyncedAndStoresError() {
        MeterReadingCharge invoice = invoice();
        when(invoiceRepository.findByInvoiceNumberForUpdate("INV-1")).thenReturn(Optional.of(invoice));
        when(client.postBill(invoice)).thenReturn(new CbmsClient.CbmsResponse(false, "500", "CBMS unavailable"));

        var result = service.syncInvoice("INV-1", "tester");

        assertFalse(result.synced());
        assertFalse(invoice.isSynced());
        assertEquals("CBMS unavailable", invoice.getCbmsLastError());
        verify(audit).recordFailure(any(), eq(1L), eq("CBMS_SYNC_FAILED"), eq("tester"), eq("INV-1"), any(), eq("500"));
    }

    private MeterReadingCharge invoice() {
        MeterReadingCharge invoice = new MeterReadingCharge();
        invoice.setId(1L); invoice.setInvoiceNumber("INV-1"); invoice.setAmount(java.math.BigDecimal.TEN);
        return invoice;
    }
}

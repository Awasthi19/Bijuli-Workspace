package com.psi.Bijuli_Workspace;

import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.PenaltyChargeRepository;
import com.psi.Bijuli_Workspace.service.CreditNoteService;
import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.service.AuditTrailService;
import com.psi.Bijuli_Workspace.service.CancellationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceStateRulesTest {
    @Mock ChargeRepository chargeRepository;
    @Mock ChargePaymentRepository chargePaymentRepository;
    @Mock PenaltyChargeRepository penaltyChargeRepository;
    @Mock LedgerEntryRepository ledgerEntryRepository;
    @Mock LedgerUtils ledgerUtils;
    @Mock AuditTrailService auditTrailService;
    @Mock CreditNoteService creditNoteService;
    private CancellationService service;

    @BeforeEach
    void setUp() {
        service = new CancellationService();
        set(service, "chargeRepository", chargeRepository);
        set(service, "chargePaymentRepository", chargePaymentRepository);
        set(service, "penaltyChargeRepository", penaltyChargeRepository);
        set(service, "ledgerEntryRepository", ledgerEntryRepository);
        set(service, "ledgerUtils", ledgerUtils);
        set(service, "auditTrailService", auditTrailService);
        set(service, "creditNoteService", creditNoteService);
    }

    @ParameterizedTest
    @CsvSource({"true,false", "false,true", "true,true"})
    void synchronizedOrExportedInvoiceCreatesCreditNoteAndCancelsChargeOnly(boolean synced, boolean exported) {
        MeterReadingCharge invoice = new MeterReadingCharge();
        invoice.setId(10L); invoice.setInvoiceNumber("INV-10"); invoice.setAmount(java.math.BigDecimal.TEN);
        invoice.setSynced(synced); invoice.setExported(exported);
        com.psi.Bijuli_Workspace.model.Customer customer = mock(com.psi.Bijuli_Workspace.model.Customer.class);
        invoice.setCustomer(customer);
        when(chargeRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(invoice));

        when(creditNoteService.createForCancellation(invoice, "tester"))
                .thenReturn(new CreditNoteResponse("CN-10", "INV-10", java.time.LocalDate.now(),
                        null, "Meter reading mismatch", null, null, invoice.getAmount(), false,
                        null, "tester", "PENDING", null, null));

        String creditNoteNumber = service.cancelCharge(10L, "tester");

        org.junit.jupiter.api.Assertions.assertEquals("CN-10", creditNoteNumber);
        org.junit.jupiter.api.Assertions.assertTrue(invoice.isCancelled());
        org.junit.jupiter.api.Assertions.assertFalse(invoice.isInvoiceCancelled());
        verify(chargeRepository).save(invoice);
        verify(creditNoteService).createForCancellation(invoice, "tester");
        verify(auditTrailService).record(any(), eq(10L), eq("CREDIT_NOTE_CREATED_FOR_CANCELLATION"), eq("tester"),
                eq("INV-10"), eq(true), any(), any(), isNull());
    }

    private static void set(Object target, String field, Object value) {
        try { var f = target.getClass().getDeclaredField(field); f.setAccessible(true); f.set(target, value); }
        catch (ReflectiveOperationException e) { throw new AssertionError(e); }
    }
}

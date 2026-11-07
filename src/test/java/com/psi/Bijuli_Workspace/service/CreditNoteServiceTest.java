package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.model.CreditNote;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditNoteServiceTest {
    @Mock CreditNoteRepository repository;
    @Mock VatRepository vatRepository;
    @Mock CbmsClient client;
    @Mock AuditTrailService audit;
    @Mock NumberGenerator numberGenerator;
    @InjectMocks CreditNoteService service;

    @Test
    void creditNoteSyncIsBlockedUntilOriginalInvoiceIsSynced() {
        MeterReadingCharge invoice = new MeterReadingCharge();
        invoice.setInvoiceNumber("INV-1");
        invoice.setSynced(false);

        CreditNote note = new CreditNote();
        note.setCreditNoteNumber("CN-1");
        note.setOriginalInvoice(invoice);
        when(repository.findByNumberForUpdate("CN-1")).thenReturn(Optional.of(note));

        var result = service.sync("CN-1", "tester");

        assertFalse(result.synced());
        assertEquals("BLOCKED_INVOICE_SYNC_FAILED", result.status());
        verifyNoInteractions(client);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void cancellationCreditNoteUsesGeneratedNumberAndFullInvoiceAmount() {
        MeterReadingCharge invoice = new MeterReadingCharge();
        invoice.setId(42L);
        invoice.setInvoiceNumber("INV-HB-0001");
        invoice.setAmount(new BigDecimal("1476.50"));
        invoice.setSynced(true);
        invoice.setYear(2083);
        invoice.setMonth(5);
        invoice.setConsumptionUnits(143);
        Customer customer = new Customer();
        customer.setCustomerNo("C-0001");
        customer.setCustomersNameEnglish("nnn");
        customer.setPanNumber("-");
        invoice.setCustomer(customer);

        Vat vat = new Vat();
        vat.setTaxableAmount(new BigDecimal("930.00"));
        vat.setVatAmount(new BigDecimal("46.50"));
        vat.setVatPercent(new BigDecimal("5.00"));
        when(repository.findFirstByOriginalInvoiceIdOrderByCreatedAtDesc(42L)).thenReturn(Optional.empty());
        when(vatRepository.findByChargeId(42L)).thenReturn(Optional.of(vat));
        when(numberGenerator.generateCreditNoteNumber()).thenReturn("CN-HB-0001");
        when(repository.save(any(CreditNote.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreditNoteResponse response = service.createForCancellation(invoice, "tester");

        assertEquals("CN-HB-0001", response.creditNoteNumber());
        assertEquals(new BigDecimal("1476.50"), response.totalInvoiceAmount());
        assertEquals(new BigDecimal("1476.50"), response.totalReturn());
        assertEquals(new BigDecimal("500.00"), response.localTaxExemptReturnValue());
        assertEquals(143, response.consumptionUnits());
        verify(numberGenerator).generateCreditNoteNumber();
    }
}

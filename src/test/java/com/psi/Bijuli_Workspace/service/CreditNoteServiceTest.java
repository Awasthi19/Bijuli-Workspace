package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.model.CreditNote;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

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
        verify(audit).recordFailure(any(), any(), any(), any(), any(), any(), any());
    }
}

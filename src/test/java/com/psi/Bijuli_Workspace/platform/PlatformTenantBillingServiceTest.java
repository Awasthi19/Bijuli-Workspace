package com.psi.Bijuli_Workspace.platform;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.psi.Bijuli_Workspace.platform.dto.*;
import com.psi.Bijuli_Workspace.platform.model.*;
import com.psi.Bijuli_Workspace.platform.repository.*;
import com.psi.Bijuli_Workspace.platform.repository.PlatformBillingCatalogRepository.ChargeType;
import com.psi.Bijuli_Workspace.platform.service.PlatformTenantBillingService;

class PlatformTenantBillingServiceTest {
    PlatformTenantBillingRepository billing = mock(PlatformTenantBillingRepository.class);
    PlatformTenantRepository tenants = mock(PlatformTenantRepository.class);
    PlatformBillingCatalogRepository catalog = mock(PlatformBillingCatalogRepository.class);
    PlatformTenantBillingService service = new PlatformTenantBillingService(billing, tenants, catalog);
    @BeforeEach void tenant() {
        when(tenants.findByIdentifier("t")).thenReturn(Optional.of(new PlatformTenant()));
    }
    @Test void rejectsOverlappingHostingBeforeSaving() {
        var existing = new PlatformTenantCharge(); existing.setId(1L);
        existing.setFromMonthBs("2083-02"); existing.setToMonthBs("2083-04");
        when(billing.findCharges("t")).thenReturn(List.of(existing));
        when(catalog.types()).thenReturn(List.of(new ChargeType(1L, "Hosting Charge", true)));
        var request = new PlatformTenantChargeRequest(); request.setChargeTypeId(1L);
        request.setFromMonthBs("2083-01"); request.setToMonthBs("2083-02"); request.setMonthlyRate(new BigDecimal("500"));
        assertThrows(IllegalArgumentException.class, () -> service.createCharge("t", request));
        verify(billing, never()).insertCharge(any(), any(), any(), any());
    }
    @Test void hostingAmountIsCalculatedOnServerAndBsDateIsConverted() {
        when(catalog.types()).thenReturn(List.of(new ChargeType(1L, "Hosting Charge", true)));
        when(billing.findCharges("t")).thenReturn(List.of());
        when(billing.insertCharge(any(), any(), any(), any())).thenReturn(1L);
        when(billing.findCharge("t", 1L)).thenReturn(Optional.of(new PlatformTenantCharge()));
        var totals = new PlatformTenantBillingTotals(); totals.setBalance(BigDecimal.ZERO);
        when(billing.findTotals("t")).thenReturn(totals);
        when(billing.findAlert("t")).thenReturn(Optional.empty());
        var request = new PlatformTenantChargeRequest(); request.setChargeTypeId(1L); request.setDescription("Hosting");
        request.setDateBs("2083-08-01"); request.setFromMonthBs("2082-12"); request.setToMonthBs("2083-02");
        request.setMonthlyRate(new BigDecimal("500")); request.setAmount(BigDecimal.ONE);
        service.createCharge("t", request);
        verify(billing).insertCharge("t", "Hosting", new BigDecimal("1500"), java.time.LocalDate.of(2026, 11, 17));
    }
    @Test void deletingChargeDoesNotDependOnPaymentAssociation() {
        when(billing.findCharge("t", 1L)).thenReturn(Optional.of(new PlatformTenantCharge()));
        var totals = new PlatformTenantBillingTotals(); totals.setBalance(BigDecimal.ZERO);
        when(billing.findTotals("t")).thenReturn(totals);
        when(billing.findAlert("t")).thenReturn(Optional.empty());
        service.deleteCharge("t", 1L);
        verify(billing).deleteCharge("t", 1L);
    }
    @Test void cannotEditAnotherTenantsPayment() {
        var request = new PlatformTenantPaymentRequest(); request.setAmount(BigDecimal.TEN);
        when(billing.findPayment("t", 2L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.updatePayment("t", 2L, request));
        verify(billing, never()).updatePayment(any(), any(), any(), any(), any(), any());
    }
}

package com.psi.Bijuli_Workspace.platform;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.psi.Bijuli_Workspace.platform.model.*;
import com.psi.Bijuli_Workspace.platform.repository.PlatformBillingCatalogRepository.HostingPlan;
import com.psi.Bijuli_Workspace.platform.service.*;

class PlatformBillingRulesTest {
    @Test void bsDateRoundTripAndInvalidDate() {
        assertEquals(LocalDate.of(2026, 11, 17), PlatformBillingRules.date("2083-08-01", null));
        assertThrows(IllegalArgumentException.class, () -> PlatformBillingRules.date("2083-08-32", null));
        assertThrows(IllegalArgumentException.class, () -> PlatformBillingRules.date("2083-8-1", null));
    }
    @Test void inclusiveMonthsAcrossYearBoundary() {
        assertEquals(3, PlatformBillingRules.months("2082-12", "2083-02"));
        assertThrows(IllegalArgumentException.class, () -> PlatformBillingRules.months("2083-02", "2082-12"));
        assertThrows(IllegalArgumentException.class, () -> PlatformBillingRules.month("2083-13"));
    }
    @Test void rejectsFractionalPaisaAndNonPositiveAmounts() {
        for (String n : List.of("0", "-1", "1.001", "1000000000000"))
            assertThrows(IllegalArgumentException.class, () -> PlatformBillingRules.money(new BigDecimal(n)));
        assertDoesNotThrow(() -> PlatformBillingRules.money(new BigDecimal("100.00")));
    }
    @Test void hostingSeparatesPartlyPaidMonthsFromUnbilledGapsAndKeepsOldRates() {
        var charge = charge(1, "2083-01", "2083-03", "1000");
        var later = charge(2, "2083-05", "2083-05", "2000");
        var report = PlatformBillingReportService.hosting("tenant1", "Tenant", new HostingPlan("2083-01", new BigDecimal("1500")),
                List.of(charge, later), List.of(payment("1500")), PlatformBillingRules.month("2083-06"));
        assertEquals(List.of("2083-02", "2083-03", "2083-05"), report.unpaidMonths());
        assertEquals(new BigDecimal("3500"), report.billedDue());
        assertEquals(List.of("2083-04", "2083-06"), report.unbilledMonths());
        assertEquals(new BigDecimal("3000"), report.unbilledAmount());
        assertEquals(new BigDecimal("6500"), report.totalPayable());
        assertEquals("2083-05", report.lastChargedMonthBs());
    }
    @Test void throughMonthExcludesFutureChargesAndFullyPaidMonths() {
        var charge = charge(1, "2082-12", "2083-03", "1000");
        var report = PlatformBillingReportService.hosting("t", "T", null, List.of(charge),
                List.of(payment("2000")), PlatformBillingRules.month("2083-02"));
        assertEquals(List.of("2083-02"), report.unpaidMonths());
        assertEquals(new BigDecimal("1000"), report.billedDue());
        assertTrue(report.unbilledMonths().isEmpty());
    }
    @Test void noChargesCountsEveryMonthFromConfiguredStart() {
        var report = PlatformBillingReportService.hosting("t", "T",
                new HostingPlan("2082-12", new BigDecimal("900")), List.of(), List.of(),
                PlatformBillingRules.month("2083-02"));
        assertEquals(List.of("2082-12", "2083-01", "2083-02"), report.unbilledMonths());
        assertEquals(new BigDecimal("2700"), report.totalPayable());
        assertNull(report.lastChargedMonthBs());
    }
    private PlatformTenantCharge charge(long id, String from, String to, String rate) {
        var c = new PlatformTenantCharge(); c.setId(id); c.setFromMonthBs(from); c.setToMonthBs(to);
        c.setMonthlyRate(new BigDecimal(rate)); return c;
    }
    private PlatformTenantPayment payment(String amount) {
        var p = new PlatformTenantPayment(); p.setAmount(new BigDecimal(amount)); return p;
    }
}

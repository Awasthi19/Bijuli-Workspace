package com.psi.Bijuli_Workspace.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.*;

@ExtendWith(MockitoExtension.class)
class PosDownloadVersionTest {
    @Mock MeterReadingChargeRepository readings;
    @Mock CustomerRepository customers;
    @Mock ChargeRepository charges;
    @Mock RateRepository rates;
    @Mock LedgerEntryRepository ledger;
    @Mock CustomerTypeRepository customerTypes;
    @Mock VatRuleRepository vatRules;
    @Mock BranchService branch;
    @InjectMocks posServiceV3 service;

    @Test
    void v4UsesAllActiveCustomersAndAlwaysIncludesMeterContext() throws Exception {
        Customer pending = customer(1L, "M-1");
        Customer completed = customer(2L, "M-2");
        Customer noBalance = customer(3L, "M-3");
        when(readings.findCustomersWithoutReadingForMonth(anyInt(), anyInt()))
                .thenReturn(List.<Object[]>of(new Object[] {1L, 100}));
        when(ledger.findCustomerIdsWithPositiveBalance()).thenReturn(List.of(2L));
        when(customers.findAllActiveCustomers()).thenReturn(List.of(pending, completed, noBalance));
        when(customers.findAllById(anyList())).thenReturn(List.of(pending, completed, noBalance));
        when(ledger.findLatestBalancesByCustomerIds(anyList()))
                .thenReturn(List.<Object[]>of(new Object[] {2L, new BigDecimal("50")}));

        var v3 = service.getDownloadSnapshot();
        assertEquals(2, v3.getCustomers().size());
        var v3Pending = v3.getCustomers().stream().filter(c -> c.getCustomerId() == 1L).findFirst().orElseThrow();
        var v3Completed = v3.getCustomers().stream().filter(c -> c.getCustomerId() == 2L).findFirst().orElseThrow();
        assertTrue(v3Pending.isRequiresMeterReading());
        assertEquals(100, v3Pending.getMeterReadingContext().getPreviousReading());
        assertFalse(v3Completed.isRequiresMeterReading());
        assertNull(v3Completed.getMeterReadingContext());
        assertNull(v3Pending.getCustomerNameNepali());

        MeterReadingCharge completedReading = new MeterReadingCharge();
        completedReading.setCustomer(completed);
        completedReading.setReading(225);
        MeterReadingCharge noBalanceReading = new MeterReadingCharge();
        noBalanceReading.setCustomer(noBalance);
        noBalanceReading.setReading(300);
        when(readings.findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(Set.of(2L, 3L)))
                .thenReturn(List.of(completedReading, noBalanceReading));

        clearInvocations(ledger, customers);
        var v4 = service.getDownloadSnapshotV4();
        assertEquals(3, v4.getCustomers().size());
        var v4Pending = v4.getCustomers().stream().filter(c -> c.getCustomerId() == 1L).findFirst().orElseThrow();
        var v4Completed = v4.getCustomers().stream().filter(c -> c.getCustomerId() == 2L).findFirst().orElseThrow();
        var v4NoBalance = v4.getCustomers().stream().filter(c -> c.getCustomerId() == 3L).findFirst().orElseThrow();
        assertTrue(v4Pending.isRequiresMeterReading());
        assertEquals(100, v4Pending.getMeterReadingContext().getPreviousReading());
        assertEquals("नाम", v4Pending.getCustomerNameNepali());
        assertFalse(v4Completed.isRequiresMeterReading());
        assertNotNull(v4Completed.getMeterReadingContext());
        assertEquals("M-2", v4Completed.getMeterReadingContext().getSerial());
        assertEquals(225, v4Completed.getMeterReadingContext().getPreviousReading());
        assertEquals("नाम", v4Completed.getCustomerNameNepali());
        assertFalse(v4NoBalance.isRequiresMeterReading());
        assertNotNull(v4NoBalance.getMeterReadingContext());
        assertEquals("M-3", v4NoBalance.getMeterReadingContext().getSerial());
        assertEquals(300, v4NoBalance.getMeterReadingContext().getPreviousReading());
        verify(ledger, never()).findCustomerIdsWithPositiveBalance();
        verify(customers, never()).findAllById(anyList());
    }

    @Test
    void emptyV4SnapshotDoesNotFetchMeterContext() throws Exception {
        when(customers.findAllActiveCustomers()).thenReturn(List.of());
        assertTrue(service.getDownloadSnapshotV4().getCustomers().isEmpty());
    }

    private Customer customer(long id, String serial) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setMeterSerial(serial);
        customer.setCustomersNameNepali("नाम");
        return customer;
    }
}

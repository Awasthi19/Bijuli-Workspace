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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
    void v4OnlyAddsMeterContextForCustomersAlreadyRead() throws Exception {
        Customer pending = customer(1L, "M-1");
        Customer completed = customer(2L, "M-2");
        when(readings.findCustomersWithoutReadingForMonth(anyInt(), anyInt()))
                .thenReturn(List.<Object[]>of(new Object[] {1L, 100}));
        when(ledger.findCustomerIdsWithPositiveBalance()).thenReturn(List.of(2L));
        when(customers.findAllById(anyList())).thenReturn(List.of(pending, completed));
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
        verify(readings, never()).findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(anySet());

        MeterReadingCharge latest = new MeterReadingCharge();
        latest.setCustomer(completed);
        latest.setReading(225);
        when(customers.findAllById(Set.of(2L))).thenReturn(List.of(completed));
        when(readings.findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(Set.of(2L)))
                .thenReturn(List.of(latest));

        var v4 = service.getDownloadSnapshotV4();
        var v4Completed = v4.getCustomers().stream().filter(c -> c.getCustomerId() == 2L).findFirst().orElseThrow();
        assertFalse(v4Completed.isRequiresMeterReading());
        assertEquals("M-2", v4Completed.getMeterReadingContext().getSerial());
        assertEquals(225, v4Completed.getMeterReadingContext().getPreviousReading());

        // The wire response differs only by the sync timestamp and added context.
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode original = mapper.valueToTree(v3);
        ObjectNode extended = mapper.valueToTree(v4);
        original.remove("syncToken");
        extended.remove("syncToken");
        extended.withArray("customers").forEach(row -> {
            if (row.get("customerId").asLong() == 2L) {
                ((ObjectNode) row).putNull("meterReadingContext");
            }
        });
        assertEquals(original, extended);
    }

    @Test
    void emptyV4SnapshotDoesNotFetchMeterContext() throws Exception {
        assertTrue(service.getDownloadSnapshotV4().getCustomers().isEmpty());
        verify(readings, never()).findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(anySet());
        verifyNoInteractions(customers);
    }

    private Customer customer(long id, String serial) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setMeterSerial(serial);
        customer.setCustomersNameNepali("नाम");
        return customer;
    }
}

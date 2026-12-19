package com.psi.Bijuli_Workspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.psi.Bijuli_Workspace.dto.posdto.v3.PosV3CustomerDTO;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.repository.VatRuleRepository;

@ExtendWith(MockitoExtension.class)
class PosServiceV4DownloadTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private MeterReadingChargeRepository meterReadingChargeRepository;
    @Mock private LedgerEntryRepository ledgerEntryRepository;
    @Mock private ChargeRepository chargeRepository;
    @Mock private RateRepository rateRepository;
    @Mock private CustomerTypeRepository customerTypeRepository;
    @Mock private ChargePaymentRepository chargePaymentRepository;
    @Mock private VatRepository vatRepository;
    @Mock private VatRuleRepository vatRuleRepository;
    @Mock private BranchService branchService;

    @InjectMocks private posServiceV3 service;

    private Customer firstCustomer;
    private Customer secondCustomer;

    @BeforeEach
    void setUp() {
        firstCustomer = new Customer();
        firstCustomer.setId(1L);
        secondCustomer = new Customer();
        secondCustomer.setId(2L);
        when(meterReadingChargeRepository.findCustomersWithoutReadingForMonth(anyInt(), anyInt()))
                .thenReturn(List.<Object[]>of(new Object[] { 1L, 10 }, new Object[] { 2L, 20 }));
    }

    @Test
    void filteredDownloadExcludesMeterReadingCustomersInOtherZones() throws Exception {
        when(customerRepository.findAllActiveCustomersByZoneId(7L)).thenReturn(List.of(firstCustomer));

        List<PosV3CustomerDTO> customers = service.getDownloadSnapshotV4(7L).getCustomers();

        assertThat(customers).extracting(PosV3CustomerDTO::getCustomerId).containsExactly(1L);
        verify(ledgerEntryRepository).findLatestBalancesByCustomerIds(eq(List.of(1L)));
        verify(chargeRepository).findByCustomerIdInAndPaidFalseAndCancelledFalse(eq(List.of(1L)));
    }

    @Test
    void downloadWithoutZoneIncludesAllActiveCustomers() throws Exception {
        when(customerRepository.findAllActiveCustomers()).thenReturn(List.of(firstCustomer, secondCustomer));

        List<PosV3CustomerDTO> customers = service.getDownloadSnapshotV4().getCustomers();

        assertThat(customers).extracting(PosV3CustomerDTO::getCustomerId).containsExactlyInAnyOrder(1L, 2L);
    }
}

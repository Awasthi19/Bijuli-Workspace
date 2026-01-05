package com.psi.Bijuli_Workspace.scheduler;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.RecurringRateSlab;
import com.psi.Bijuli_Workspace.model.RecurringRates;
import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.RecurringRateSlabRepository;
import com.psi.Bijuli_Workspace.repository.RecurringRatesRepository;
import com.psi.Bijuli_Workspace.repository.VerifiedMeterReadingDateRepository;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Component
public class MonthlyChargeScheduler {

    private final CustomerRepository customerRepository;
    private final RecurringRatesRepository recurringRatesRepository;
    private final ChargeRepository chargeRepository;
    private final LedgerUtils ledgerUtils;
    private final RecurringRateSlabRepository recurringRateSlabRepository;
    private final VerifiedMeterReadingDateRepository verifiedMeterReadingDateRepository;

    public MonthlyChargeScheduler(
            CustomerRepository customerRepository,
            RecurringRatesRepository recurringRatesRepository,
            ChargeRepository chargeRepository,
            LedgerUtils ledgerUtils,
            RecurringRateSlabRepository recurringRateSlabRepository,
            VerifiedMeterReadingDateRepository verifiedMeterReadingDateRepository) {

        this.customerRepository = customerRepository;
        this.recurringRatesRepository = recurringRatesRepository;
        this.chargeRepository = chargeRepository;
        this.ledgerUtils = ledgerUtils;
        this.recurringRateSlabRepository = recurringRateSlabRepository;
        this.verifiedMeterReadingDateRepository = verifiedMeterReadingDateRepository;
    }

    /*
     * =====================================
     * Tenant-specific schedulers
     * =====================================
     */

    // Tenant 1 → 1:00 AM daily
    @Scheduled(cron = "0 0 1 * * *")
    public void applyMonthlyRecurringChargesTenant1() {
        runForTenant("tenant1");
    }

    // Tenant 2 → 1:15 AM daily
    @Scheduled(cron = "0 15 1 * * *")
    public void applyMonthlyRecurringChargesTenant2() {
        runForTenant("tenant2");
    }

    /*
     * =====================================
     * Core runner
     * =====================================
     */
    private void runForTenant(String tenantId) {

        System.out.println(" Monthly Recurring Charge Job started for " + tenantId);

        try {
            BSDate bsDate = BSDateConverter.getCurrentBSDate();

            // Run only on BS day 22
            if (bsDate.getBsDay() != 22) {
            return;
            }

            try {
                TenantContext.setTenant(tenantId);
                applyRecurringChargesForTenant(
                        tenantId,
                        bsDate.getBsYear(),
                        bsDate.getBsMonth());
            } finally {
                TenantContext.clear();
            }

        } catch (Exception e) {
            System.err.println(
                    " Scheduler failure for tenant "
                            + tenantId + " : " + e.getMessage());
        }
    }

    /*
     * =====================================
     * Tenant processing logic
     * =====================================
     */
    private void applyRecurringChargesForTenant(
            String tenantId, int bsYear, int bsMonth) {

        System.out.println(
                " Applying recurring charges for tenant: " + tenantId);

        List<Customer> customers = customerRepository.findAllByActiveStatus(true);

        List<RecurringRates> rates = recurringRatesRepository.findByActiveTrue();

        /*
         * ------------------------------
         * 1. Preload slabs
         * ------------------------------
         */
        Map<String, BigDecimal> slabAmountMap = recurringRateSlabRepository.findByRecurringRateIn(rates)
                .stream()
                .collect(Collectors.toMap(
                        s -> slabKey(
                                s.getRecurringRate().getId(),
                                s.getAmpereRating().getAmpereRating(),
                                s.getCustomerType().getCustomerTypeName()),
                        RecurringRateSlab::getAmount,
                        (a, b) -> a));

        List<AdministrativeCharge> chargesToLedger = new ArrayList<>();

        /*
         * ------------------------------
         * 2. Fetch Verified Meter Reading Config (ONCE)
         * ------------------------------
         */
        VerifiedMeterReadingDate config = verifiedMeterReadingDateRepository.findFirstByOrderByIdAsc();

        if (config == null) {
            System.err.println("VerifiedMeterReadingDate config not found.");
            return;
        }

        /*
         * ------------------------------
         * 3. Calculate VERIFIED DATE (BS → AD)
         * ------------------------------
         */
        int verifiedYear = bsYear;
        int verifiedMonth = bsMonth + config.getNextMonth();

        if (verifiedMonth > 12) {
            verifiedMonth = verifiedMonth % 12;
            verifiedYear++;
        }

        int verifiedDay = config.getDay();

        LocalDate verifiedADDate = BSDateConverter.convertToAD(
                verifiedYear,
                verifiedMonth,
                verifiedDay);

        LocalDateTime verifiedDate = verifiedADDate.atStartOfDay();

        String monthSuffix = bsYear + "/" + bsMonth;

        /*
         * ------------------------------
         * 2. Build expected charges
         * ------------------------------
         */
        for (Customer customer : customers) {
            for (RecurringRates rate : rates) {

                BigDecimal amount = slabAmountMap.getOrDefault(
                        slabKey(
                                rate.getId(),
                                customer.getAmpereRating().getAmpereRating(),
                                customer.getCustomerType().getCustomerTypeName()),
                        rate.getBaseAmount());

                if (amount == null)
                    continue;

                AdministrativeCharge charge = new AdministrativeCharge();
                charge.setCustomer(customer);
                charge.setAmount(amount);
                charge.setPenaltyApplicable(rate.isPenaltyApplicable());
                charge.setDescription(
                        rate.getDescription() + " - " + monthSuffix);

                charge.setCreatedDate(verifiedDate);

                charge.setDedupKey(buildDedupKey(
                        customer.getId(),
                        rate.getId(),
                        rate.getDescription(),
                        bsYear,
                        bsMonth));

                chargesToLedger.add(charge);
            }
        }

        if (chargesToLedger.isEmpty()) {
            System.out.println(" No charges generated.");
            return;
        }

        /*
         * ------------------------------
         * 3. Deduplication
         * ------------------------------
         */
        List<String> dedupKeys = chargesToLedger.stream()
                .map(AdministrativeCharge::getDedupKey)
                .toList();

        Set<String> existingKeys = new HashSet<>(
                chargeRepository.findExistingDedupKeys(dedupKeys));

        chargesToLedger.removeIf(c -> existingKeys.contains(c.getDedupKey()));

        if (chargesToLedger.isEmpty()) {
            System.out.println(
                    " All charges already exist. Nothing to apply.");
            return;
        }

        /*
         * ------------------------------
         * 4. Batch ledger insert
         * ------------------------------
         */
        try {
            ledgerUtils.addChargesToLedgerBatch(
                    chargesToLedger,
                    "system-scheduler");

            System.out.println(
                    " Charges applied for "
                            + tenantId + " : "
                            + chargesToLedger.size());

        } catch (DataIntegrityViolationException e) {
            System.err.println(
                    " Duplicate detected at DB level for "
                            + tenantId);
        }
    }

    /*
     * =====================================
     * Helpers
     * =====================================
     */
    private String slabKey(Long rateId, String amp, String type) {
        return rateId + "|" + amp + "|" + type;
    }

    private String buildDedupKey(
            Long customerId, Long rateId,
            String description, int year, int month) {

        return customerId
                + "|" + rateId
                + "|" + description
                + "|" + year
                + "|" + month;
    }
}

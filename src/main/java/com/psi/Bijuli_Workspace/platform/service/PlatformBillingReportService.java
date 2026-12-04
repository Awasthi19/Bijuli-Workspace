package com.psi.Bijuli_Workspace.platform.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.psi.Bijuli_Workspace.platform.model.*;
import com.psi.Bijuli_Workspace.platform.repository.*;
import com.psi.Bijuli_Workspace.platform.repository.PlatformBillingCatalogRepository.HostingPlan;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class PlatformBillingReportService {
    public record ChargeReport(String tenantIdentifier, String tenantName, String utilityType, Long id, String dateBs,
            Long chargeTypeId, String chargeType, String description, String reference,
            BigDecimal amount, BigDecimal paid, BigDecimal balance, String fromMonthBs, String toMonthBs) {}
    public record TenantReport(String tenantIdentifier, String tenantName, String utilityType, BigDecimal charges,
            BigDecimal payments, BigDecimal balance) {}
    public record HostingReport(String tenantIdentifier, String tenantName, String utilityType, HostingPlan plan,
            String lastChargedMonthBs, List<String> unpaidMonths, BigDecimal billedDue,
            List<String> unbilledMonths, BigDecimal unbilledAmount, BigDecimal totalPayable) {}
    public record Report(String asOfMonthBs, List<TenantReport> tenants, List<ChargeReport> charges,
            List<HostingReport> hosting) {}

    private final PlatformTenantRepository tenants;
    private final PlatformTenantBillingRepository billing;
    private final PlatformBillingCatalogRepository catalog;

    public PlatformBillingReportService(PlatformTenantRepository tenants,
            PlatformTenantBillingRepository billing, PlatformBillingCatalogRepository catalog) {
        this.tenants = tenants; this.billing = billing; this.catalog = catalog;
    }

    public String todayBs() {
        return BSDateConverter.convertADToBSString(LocalDate.now(ZoneId.of("Asia/Kathmandu")));
    }

    @Transactional(readOnly = true, isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Report report(String tenantIdentifier, String asOfMonthBs) {
        String month = asOfMonthBs == null || asOfMonthBs.isBlank() ? todayBs().substring(0, 7) : asOfMonthBs;
        int through = PlatformBillingRules.month(month);
        var selected = tenants.findAll().stream()
                .filter(t -> tenantIdentifier == null || tenantIdentifier.isBlank()
                        || t.getIdentifier().equals(tenantIdentifier)).toList();
        if (tenantIdentifier != null && !tenantIdentifier.isBlank() && selected.isEmpty())
            throw new IllegalArgumentException("Tenant not found");
        var types = catalog.types();
        List<TenantReport> tenantRows = new ArrayList<>();
        List<ChargeReport> chargeRows = new ArrayList<>();
        List<HostingReport> hostingRows = new ArrayList<>();
        for (var tenant : selected) {
            String identifier = tenant.getIdentifier();
            var charges = billing.findCharges(identifier);
            var payments = billing.findPayments(identifier);
            BigDecimal totalCharges = charges.stream().map(PlatformTenantCharge::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalPayments = payments.stream().map(PlatformTenantPayment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<Long, BigDecimal> allocations = allocatePayments(charges, payments);
            tenantRows.add(new TenantReport(identifier, tenant.getName(), tenant.getUtilityType(), totalCharges, totalPayments,
                    totalCharges.subtract(totalPayments)));
            for (var charge : charges) {
                var type = types.stream().filter(t -> t.id().equals(charge.getChargeTypeId())).findFirst();
                BigDecimal paid = allocations.getOrDefault(charge.getId(), BigDecimal.ZERO);
                chargeRows.add(new ChargeReport(identifier, tenant.getName(), tenant.getUtilityType(), charge.getId(), charge.getDateBs(),
                        charge.getChargeTypeId(), type.map(t -> t.name()).orElse("Unclassified"),
                        charge.getDescription(), charge.getReference(), charge.getAmount(), paid,
                        charge.getAmount().subtract(paid), charge.getFromMonthBs(), charge.getToMonthBs()));
            }
            hostingRows.add(hosting(identifier, tenant.getName(), tenant.getUtilityType(), catalog.plan(identifier).orElse(null),
                    charges, payments, through));
        }
        return new Report(month, tenantRows, chargeRows, hostingRows);
    }

    static BigDecimal paidFor(PlatformTenantCharge charge, List<PlatformTenantPayment> payments) {
        return allocatePayments(List.of(charge), payments).getOrDefault(charge.getId(), BigDecimal.ZERO);
    }

    /**
     * Allocates account-level credits to charges only for report presentation.
     * No payment-to-charge relationship is persisted.
     */
    private static Map<Long, BigDecimal> allocatePayments(List<PlatformTenantCharge> charges,
            List<PlatformTenantPayment> payments) {
        List<PlatformTenantCharge> orderedCharges = charges.stream()
                .sorted(Comparator.comparing(PlatformTenantCharge::getChargeDate,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(PlatformTenantCharge::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        List<PlatformTenantPayment> orderedPayments = payments.stream()
                .sorted(Comparator.comparing(PlatformTenantPayment::getPaymentDate,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(PlatformTenantPayment::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        Map<Long, BigDecimal> allocated = new HashMap<>();
        int chargeIndex = 0;
        for (var payment : orderedPayments) {
            BigDecimal remainingPayment = payment.getAmount() == null ? BigDecimal.ZERO : payment.getAmount();
            while (remainingPayment.signum() > 0 && chargeIndex < orderedCharges.size()) {
                var charge = orderedCharges.get(chargeIndex);
                BigDecimal alreadyPaid = allocated.getOrDefault(charge.getId(), BigDecimal.ZERO);
                BigDecimal outstanding = chargeAmount(charge).subtract(alreadyPaid).max(BigDecimal.ZERO);
                if (outstanding.signum() == 0) {
                    chargeIndex++;
                    continue;
                }
                BigDecimal applied = remainingPayment.min(outstanding);
                allocated.merge(charge.getId(), applied, BigDecimal::add);
                remainingPayment = remainingPayment.subtract(applied);
                if (applied.compareTo(outstanding) >= 0) chargeIndex++;
            }
        }
        return allocated;
    }

    private static BigDecimal chargeAmount(PlatformTenantCharge charge) {
        if (charge.getAmount() != null) return charge.getAmount();
        if (charge.getFromMonthBs() == null || charge.getToMonthBs() == null || charge.getMonthlyRate() == null)
            return BigDecimal.ZERO;
        int months = PlatformBillingRules.month(charge.getToMonthBs())
                - PlatformBillingRules.month(charge.getFromMonthBs()) + 1;
        return charge.getMonthlyRate().multiply(BigDecimal.valueOf(Math.max(months, 0)));
    }

    // Account-level payments are allocated to the oldest charge months for report presentation.
    public static HostingReport hosting(String tenant, String name, HostingPlan plan,
            List<PlatformTenantCharge> charges, List<PlatformTenantPayment> payments, int through) {
        return hosting(tenant, name, "BIDDHUT", plan, charges, payments, through);
    }

    public static HostingReport hosting(String tenant, String name, String utilityType, HostingPlan plan,
            List<PlatformTenantCharge> charges, List<PlatformTenantPayment> payments, int through) {
        Set<Integer> billed = new TreeSet<>();
        List<String> unpaid = new ArrayList<>();
        BigDecimal due = BigDecimal.ZERO;
        Integer last = null;
        Map<Long, BigDecimal> allocations = allocatePayments(charges, payments);
        for (var charge : charges) {
            if (charge.getFromMonthBs() == null || charge.getMonthlyRate() == null) continue;
            int start = PlatformBillingRules.month(charge.getFromMonthBs());
            int end = PlatformBillingRules.month(charge.getToMonthBs());
            last = last == null ? end : Math.max(last, end);
            BigDecimal remainingPayment = allocations.getOrDefault(charge.getId(), BigDecimal.ZERO);
            for (int m = start; m <= end; m++) {
                billed.add(m);
                BigDecimal covered = remainingPayment.max(BigDecimal.ZERO).min(charge.getMonthlyRate());
                remainingPayment = remainingPayment.subtract(covered);
                if (m <= through) {
                    BigDecimal balance = charge.getMonthlyRate().subtract(covered);
                    due = due.add(balance);
                    if (balance.signum() > 0) unpaid.add(PlatformBillingRules.monthLabel(m));
                }
            }
        }
        List<String> unbilled = new ArrayList<>();
        if (plan != null) {
            for (int m = PlatformBillingRules.month(plan.startMonthBs()); m <= through; m++)
                if (!billed.contains(m)) unbilled.add(PlatformBillingRules.monthLabel(m));
        }
        Collections.sort(unpaid);
        BigDecimal estimate = plan == null ? BigDecimal.ZERO
                : plan.monthlyRate().multiply(BigDecimal.valueOf(unbilled.size()));
        return new HostingReport(tenant, name, utilityType, plan, last == null ? null : PlatformBillingRules.monthLabel(last),
                unpaid, due, unbilled, estimate, due.add(estimate));
    }
}

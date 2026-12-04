package com.psi.Bijuli_Workspace.platform.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantBillingAlertRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantBillingSummaryResponse;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantChargeRequest;
import com.psi.Bijuli_Workspace.platform.dto.PlatformTenantPaymentRequest;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantBillingAlert;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantBillingTotals;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantCharge;
import com.psi.Bijuli_Workspace.platform.model.PlatformTenantPayment;
import com.psi.Bijuli_Workspace.platform.repository.PlatformTenantBillingRepository;
import com.psi.Bijuli_Workspace.platform.repository.PlatformTenantRepository;
import com.psi.Bijuli_Workspace.platform.repository.PlatformBillingCatalogRepository;

@Service
public class PlatformTenantBillingService {

    private static final String DEFAULT_ALERT_MESSAGE = "Your SaaS account has an outstanding balance of NPR %s.";

    private final PlatformTenantBillingRepository billingRepository;
    private final PlatformTenantRepository tenantRepository;
    private final PlatformBillingCatalogRepository catalog;

    public PlatformTenantBillingService(PlatformTenantBillingRepository billingRepository,
            PlatformTenantRepository tenantRepository, PlatformBillingCatalogRepository catalog) {
        this.billingRepository = billingRepository;
        this.tenantRepository = tenantRepository;
        this.catalog = catalog;
    }

    public PlatformTenantBillingSummaryResponse getSummary(String tenantIdentifier) {
        String identifier = requireTenant(tenantIdentifier);
        PlatformTenantBillingTotals totals = billingRepository.findTotals(identifier);
        PlatformTenantBillingAlert alert = syncAlert(identifier, totals.getBalance());

        PlatformTenantBillingSummaryResponse response = new PlatformTenantBillingSummaryResponse();
        response.setTenantIdentifier(identifier);
        response.setTotalCharges(totals.getTotalCharges());
        response.setTotalPayments(totals.getTotalPayments());
        response.setBalance(totals.getBalance());
        response.setDueAmount(dueAmount(totals.getBalance()));
        response.setDue(totals.getBalance().compareTo(BigDecimal.ZERO) > 0);
        response.setAlert(alert);
        return response;
    }

    public List<PlatformTenantCharge> getCharges(String tenantIdentifier) {
        return billingRepository.findCharges(requireTenant(tenantIdentifier));
    }

    public List<PlatformTenantPayment> getPayments(String tenantIdentifier) {
        return billingRepository.findPayments(requireTenant(tenantIdentifier));
    }

    @Transactional
    public PlatformTenantCharge createCharge(String tenantIdentifier, PlatformTenantChargeRequest request) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        prepareCharge(identifier, null, request);
        validateChargeRequest(request);
        LocalDate chargeDate = PlatformBillingRules.date(request.getDateBs(), request.getChargeDate());
        Long chargeId = billingRepository.insertCharge(identifier, request.getDescription().trim(), request.getAmount(),
                chargeDate);
        billingRepository.saveChargeDetails(identifier, chargeId, request);
        BigDecimal balance = billingRepository.findTotals(identifier).getBalance();
        syncAlert(identifier, balance);
        return billingRepository.findCharge(identifier, chargeId)
                .orElseThrow(() -> new IllegalStateException("Charge not found after save: " + chargeId));
    }

    @Transactional
    public PlatformTenantPayment createPayment(String tenantIdentifier, PlatformTenantPaymentRequest request) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        validatePaymentRequest(request);

        LocalDate paymentDate = PlatformBillingRules.date(request.getDateBs(), request.getPaymentDate());
        Long paymentId = billingRepository.insertPayment(identifier, request.getAmount(),
                paymentDate, trimToNull(request.getDescription()), trimToNull(request.getReference()));
        BigDecimal balance = billingRepository.findTotals(identifier).getBalance();
        syncAlert(identifier, balance);
        return billingRepository.findPayments(identifier).stream()
                .filter(payment -> payment.getId().equals(paymentId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Payment not found after save: " + paymentId));
    }

    @Transactional
    public PlatformTenantCharge updateCharge(String tenantIdentifier, Long chargeId,
            PlatformTenantChargeRequest request) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        prepareCharge(identifier, chargeId, request);
        validateChargeRequest(request);
        billingRepository.findCharge(identifier, chargeId)
                .orElseThrow(() -> new IllegalArgumentException("Charge does not belong to this tenant"));
        LocalDate chargeDate = PlatformBillingRules.date(request.getDateBs(), request.getChargeDate());
        billingRepository.updateCharge(identifier, chargeId, request.getDescription().trim(), request.getAmount(),
                chargeDate);
        billingRepository.saveChargeDetails(identifier, chargeId, request);
        syncAlert(identifier, billingRepository.findTotals(identifier).getBalance());
        return billingRepository.findCharge(identifier, chargeId)
                .orElseThrow(() -> new IllegalStateException("Charge not found after update: " + chargeId));
    }

    @Transactional
    public void deleteCharge(String tenantIdentifier, Long chargeId) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        billingRepository.findCharge(identifier, chargeId)
                .orElseThrow(() -> new IllegalArgumentException("Charge does not belong to this tenant"));
        billingRepository.deleteCharge(identifier, chargeId);
        syncAlert(identifier, billingRepository.findTotals(identifier).getBalance());
    }

    @Transactional
    public PlatformTenantPayment updatePayment(String tenantIdentifier, Long paymentId,
            PlatformTenantPaymentRequest request) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        validatePaymentRequest(request);
        billingRepository.findPayment(identifier, paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment does not belong to this tenant"));
        LocalDate paymentDate = PlatformBillingRules.date(request.getDateBs(), request.getPaymentDate());
        billingRepository.updatePayment(identifier, paymentId, request.getAmount(), paymentDate,
                trimToNull(request.getDescription()), trimToNull(request.getReference()));
        syncAlert(identifier, billingRepository.findTotals(identifier).getBalance());
        return billingRepository.findPayment(identifier, paymentId)
                .orElseThrow(() -> new IllegalStateException("Payment not found after update: " + paymentId));
    }

    @Transactional
    public void deletePayment(String tenantIdentifier, Long paymentId) {
        String identifier = requireTenant(tenantIdentifier);
        billingRepository.lockTenant(identifier);
        billingRepository.findPayment(identifier, paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment does not belong to this tenant"));
        billingRepository.deletePayment(identifier, paymentId);
        syncAlert(identifier, billingRepository.findTotals(identifier).getBalance());
    }

    @Transactional
    public PlatformTenantBillingAlert updateAlert(String tenantIdentifier, PlatformTenantBillingAlertRequest request) {
        String identifier = requireTenant(tenantIdentifier);
        if (request == null) {
            throw new IllegalArgumentException("Alert request is required");
        }
        PlatformTenantBillingTotals totals = billingRepository.findTotals(identifier);
        BigDecimal due = dueAmount(totals.getBalance());
        Optional<PlatformTenantBillingAlert> existing = billingRepository.findAlert(identifier);
        boolean enabled = request.getEnabled() == null
                ? existing.map(PlatformTenantBillingAlert::isEnabled).orElse(true)
                : request.getEnabled();
        String message = request.getMessage() == null || request.getMessage().isBlank()
                ? existing.map(PlatformTenantBillingAlert::getMessage).orElse(defaultMessage(due))
                : request.getMessage().trim();
        boolean active = enabled && due.compareTo(BigDecimal.ZERO) > 0;

        if (existing.isPresent()) {
            billingRepository.updateAlert(identifier, enabled, active, message, due);
        } else {
            billingRepository.createAlert(identifier, enabled, active, message, due);
        }
        return billingRepository.findAlert(identifier).orElseThrow();
    }

    public Optional<PlatformTenantBillingAlert> getAlert(String tenantIdentifier) {
        return billingRepository.findAlert(requireTenant(tenantIdentifier))
                .filter(PlatformTenantBillingAlert::isActive);
    }

    private PlatformTenantBillingAlert syncAlert(String identifier, BigDecimal balance) {
        BigDecimal due = dueAmount(balance);
        Optional<PlatformTenantBillingAlert> existing = billingRepository.findAlert(identifier);
        if (existing.isEmpty()) {
            if (due.compareTo(BigDecimal.ZERO) > 0) {
                billingRepository.createAlert(identifier, true, true, defaultMessage(due), due);
                return billingRepository.findAlert(identifier).orElseThrow();
            }
            return null;
        }

        PlatformTenantBillingAlert alert = existing.get();
        String message = alert.getMessage() == null || alert.getMessage().isBlank()
                ? defaultMessage(due)
                : alert.getMessage();
        boolean active = alert.isEnabled() && due.compareTo(BigDecimal.ZERO) > 0;
        billingRepository.updateAlert(identifier, alert.isEnabled(), active, message, due);
        return billingRepository.findAlert(identifier).orElseThrow();
    }

    private String requireTenant(String tenantIdentifier) {
        if (tenantIdentifier == null || tenantIdentifier.isBlank()) {
            throw new IllegalArgumentException("Tenant identifier is required");
        }
        String identifier = tenantIdentifier.trim();
        tenantRepository.findByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found: " + identifier));
        return identifier;
    }

    private void validateChargeRequest(PlatformTenantChargeRequest request) {
        if (request == null || request.getDescription() == null || request.getDescription().isBlank()) {
            throw new IllegalArgumentException("Charge description is required");
        }
        PlatformBillingRules.money(request.getAmount());
    }

    private void validatePaymentRequest(PlatformTenantPaymentRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Payment details are required");
        }
        PlatformBillingRules.money(request.getAmount());
    }

    private void prepareCharge(String tenant, Long id, PlatformTenantChargeRequest request) {
        if (request == null) throw new IllegalArgumentException("Charge details are required");
        var type = request.getChargeTypeId() == null ? null : catalog.types().stream()
                .filter(t -> t.id().equals(request.getChargeTypeId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Select a valid charge type"));
        if (type != null && type.hosting()) {
            int count = PlatformBillingRules.months(request.getFromMonthBs(), request.getToMonthBs());
            PlatformBillingRules.money(request.getMonthlyRate());
            int from = PlatformBillingRules.month(request.getFromMonthBs());
            int to = PlatformBillingRules.month(request.getToMonthBs());
            boolean overlaps = billingRepository.findCharges(tenant).stream()
                    .filter(c -> !c.getId().equals(id) && c.getFromMonthBs() != null)
                    .anyMatch(c -> PlatformBillingRules.month(c.getFromMonthBs()) <= to
                            && PlatformBillingRules.month(c.getToMonthBs()) >= from);
            if (overlaps) throw new IllegalArgumentException("Hosting has already been charged for part of this period");
            request.setAmount(request.getMonthlyRate().multiply(BigDecimal.valueOf(count)));
        } else {
            request.setFromMonthBs(null);
            request.setToMonthBs(null);
            request.setMonthlyRate(null);
        }
        request.setReference(trimToNull(request.getReference()));
        if (request.getReference() != null && request.getReference().length() > 200)
            throw new IllegalArgumentException("Voucher / bill number must be at most 200 characters");
    }

    private BigDecimal dueAmount(BigDecimal balance) {
        return balance.compareTo(BigDecimal.ZERO) > 0 ? balance : BigDecimal.ZERO;
    }

    private String defaultMessage(BigDecimal due) {
        return DEFAULT_ALERT_MESSAGE.formatted(due.stripTrailingZeros().toPlainString());
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

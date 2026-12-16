package com.psi.Bijuli_Workspace.customerportal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.ConsumptionPoint;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Dashboard;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Branding;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.LoginRequest;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.LoginResponse;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Profile;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.Statement;
import com.psi.Bijuli_Workspace.customerportal.CustomerPortalDtos.StatementRow;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.platform.service.PlatformTenantService;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ChargeDescriptionFormatter;
import com.psi.Bijuli_Workspace.utils.DateFormatterUtil;
import com.psi.Bijuli_Workspace.utils.JwtUtil;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class CustomerPortalService {
    private static final long LOGIN_WINDOW_MILLIS = 15 * 60 * 1000L;
    private static final int MAX_LOGIN_ATTEMPTS = 10;
    private final Map<String, LoginAttempts> loginAttempts = new ConcurrentHashMap<>();
    private final CustomerRepository customers;
    private final LedgerEntryRepository ledgerEntries;
    private final ChargePaymentRepository chargePayments;
    private final ChargeRepository charges;
    private final LedgerUtils ledgerUtils;
    private final BranchRepository branches;
    private final MeterReadingChargeRepository meterReadings;
    private final PlatformTenantService tenants;
    private final TenantProperties tenantProperties;
    private final JwtUtil jwtUtil;

    public CustomerPortalService(CustomerRepository customers, LedgerEntryRepository ledgerEntries,
            ChargePaymentRepository chargePayments, ChargeRepository charges, LedgerUtils ledgerUtils,
            MeterReadingChargeRepository meterReadings,
            BranchRepository branches, PlatformTenantService tenants, TenantProperties tenantProperties,
            JwtUtil jwtUtil) {
        this.customers = customers;
        this.ledgerEntries = ledgerEntries;
        this.chargePayments = chargePayments;
        this.charges = charges;
        this.ledgerUtils = ledgerUtils;
        this.branches = branches;
        this.meterReadings = meterReadings;
        this.tenants = tenants;
        this.tenantProperties = tenantProperties;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        String tenant = request.tenant().trim();
        String customerNo = request.customerNo().trim();
        String loginKey = tenant + ":" + customerNo;
        checkLoginAttempts(loginKey);
        String mobile = normalizeMobile(request.mobileNumber());
        if (!mobile.matches("98[0-9]{8}")) {
            throw invalidLogin();
        }
        if (!tenantProperties.isValidTenant(tenant) ||
                tenants.getOnlinePaymentEnabledTenants().stream()
                        .noneMatch(t -> tenant.equals(t.getIdentifier()))) {
            throw invalidLogin();
        }

        try {
            TenantContext.setTenant(tenant);
            Customer customer = customers.findByCustomerNoNumeric(Long.parseLong(customerNo))
                    .filter(Customer::isActive)
                    .filter(c -> normalizeMobile(c.getMobileNumber())
                            .equals(mobile))
                    .orElseThrow(CustomerPortalService::invalidLogin);
            loginAttempts.remove(loginKey);
            String token = jwtUtil.generateCustomerToken(customer.getId(), tenant);
            return new LoginResponse(token, "Bearer", null,
                    profile(customer, tenant));
        } catch (NumberFormatException e) {
            throw invalidLogin();
        } finally {
            TenantContext.clear();
        }
    }

    @Transactional(readOnly = true)
    public Profile profile(CustomerPrincipal principal) {
        return profile(customer(principal), principal.tenant());
    }

    @Transactional(readOnly = true)
    public Dashboard dashboard(CustomerPrincipal principal, String baseUrl) {
        Long customerId = customer(principal).getId();
        List<ConsumptionPoint> trend = new ArrayList<>(meterReadings
                .findByCustomerIdAndCancelledFalseOrderByYearDescMonthDescIdDesc(
                        customerId, PageRequest.of(0, 6))
                .getContent().stream()
                .map(m -> new ConsumptionPoint(m.getYear(), m.getMonth(),
                        m.getConsumptionUnits(), m.getReading()))
                .toList());
        java.util.Collections.reverse(trend);
        int totalUnits = trend.stream().mapToInt(ConsumptionPoint::units).sum();
        int highestUnits = trend.stream().mapToInt(ConsumptionPoint::units).max().orElse(0);
        int lowestUnits = trend.stream().mapToInt(ConsumptionPoint::units).min().orElse(0);
        BigDecimal averageMonthlyUnits = trend.isEmpty()
                ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(totalUnits)
                        .divide(BigDecimal.valueOf(trend.size()), 2, RoundingMode.HALF_UP);
        ConsumptionPoint latestReading = trend.isEmpty() ? null : trend.get(trend.size() - 1);
        Branch branch = branches.findTopByOrderByIdAsc().orElse(null);
        Branding branding = new Branding(
                branch == null ? null : branch.getName(),
                assetUrl(baseUrl, branch == null ? null : branch.getLogo()),
                assetUrl(baseUrl, branch == null ? null : branch.getTitlephoto()),
                assetUrl(baseUrl, branch == null ? null : branch.getPhoto()),
                assetUrl(baseUrl, branch == null ? null : branch.getReceiptLogo()));
        return new Dashboard(branding, trend, averageMonthlyUnits, totalUnits, highestUnits,
                lowestUnits, latestReading);
    }

    private static String assetUrl(String baseUrl, String path) {
        if (path == null || path.isBlank()) return null;
        if (path.startsWith("http://") || path.startsWith("https://") || path.startsWith("data:")) {
            return path;
        }
        String normalizedBase = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        String normalizedPath = path.startsWith("/") ? path : "/" + path;
        return normalizedBase + UriUtils.encodePath(normalizedPath, StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public Statement statement(CustomerPrincipal principal, int page, int size) {
        customer(principal);
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page or size");
        }
        Page<LedgerEntry> receipts = ledgerEntries.findCustomerReceiptEntries(
                principal.customerId(), PageRequest.of(page, size));
        List<ReceiptNumber> receiptNumbers = receipts.getContent().stream()
                .map(LedgerEntry::getReceiptNumber).toList();
        Map<Long, List<ChargePayment>> paymentsByReceipt = new HashMap<>();
        if (!receiptNumbers.isEmpty()) {
            for (ChargePayment cp : chargePayments.findByReceiptNumberIn(receiptNumbers)) {
                if (!cp.isCancelled()) {
                    paymentsByReceipt.computeIfAbsent(cp.getReceiptNumber().getId(), ignored -> new ArrayList<>())
                            .add(cp);
                }
            }
        }

        List<StatementRow> rows = new ArrayList<>();
        for (LedgerEntry entry : receipts.getContent()) {
            List<ChargePayment> paidCharges = paymentsByReceipt.getOrDefault(
                    entry.getReceiptNumber().getId(), List.of());
            rows.addAll(receiptLines(entry, paidCharges));
            rows.add(receiptRow(entry));
        }
        List<Charge> unpaidCharges = charges.findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(
                principal.customerId());
        for (Charge charge : unpaidCharges) {
            BigDecimal unpaidAmount = charge.getAmount().subtract(chargePayments.sumPaidAmount(charge.getId()));
            if (unpaidAmount.signum() <= 0) {
                continue;
            }

            String paymentDate = DateFormatterUtil.formatToBSWithTime(charge.getCreatedDate());
            rows.add(new StatementRow("UNPAID_CHARGE", null, null, paymentDate, charge.getId(),
                    chargeType(charge), ChargeDescriptionFormatter.format(charge), unpaidAmount, null));

            if (charge.isPenaltyApplicable()) {
                BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);
                if (penalty.signum() > 0) {
                    rows.add(new StatementRow("UNPAID_PENALTY", null, null, paymentDate, charge.getId(),
                            "PENALTY", ChargeDescriptionFormatter.formatPenalty(charge), penalty, null));
                }
            }
        }
        return new Statement(page, size, receipts.getTotalElements(), receipts.getTotalPages(),
                receipts.hasNext(), rows);
    }

    private Customer customer(CustomerPrincipal principal) {
        return customers.findById(principal.customerId())
                .filter(Customer::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Customer unavailable"));
    }

    private Profile profile(Customer customer, String tenant) {
        String name = customer.getCustomersNameEnglish();
        if (name == null || name.isBlank()) {
            name = customer.getCustomersNameNepali();
        }
        String mobile = normalizeMobile(customer.getMobileNumber());
        String storedNumber = customer.getCustomerNo();
        Long onlinePaymentNumber = null;
        if (storedNumber != null && storedNumber.matches("C-[0-9]+")) {
            onlinePaymentNumber = Long.parseLong(storedNumber.substring(2));
        }
        return new Profile(storedNumber, onlinePaymentNumber, name, tenant, mobile);
    }

    private static StatementRow paidChargeRow(LedgerEntry entry, ChargePayment payment) {
        Charge charge = payment.getCharge();
        return new StatementRow("PAID_CHARGE", entry.getReceiptNumber().getId(),
                entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()), charge.getId(),
                chargeType(charge), ChargeDescriptionFormatter.format(charge), payment.getAmount(), null);
    }

    private static List<StatementRow> receiptLines(LedgerEntry entry, List<ChargePayment> payments) {
        List<StatementRow> rows = new ArrayList<>(payments.stream()
                .sorted(Comparator.comparing(ChargePayment::getId))
                .map(cp -> paidChargeRow(entry, cp)).toList());
        BigDecimal allocated = payments.stream().map(ChargePayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (entry.getCredit().compareTo(allocated) > 0) {
            rows.add(new StatementRow("ADVANCE_CREDIT", entry.getReceiptNumber().getId(),
                    entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()), null,
                    null, "Advance credit", entry.getCredit().subtract(allocated), null));
        }
        return rows;
    }

    private static StatementRow receiptRow(LedgerEntry entry) {
        return new StatementRow("RECEIPT", entry.getReceiptNumber().getId(),
                entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()), null,
                null, null, entry.getCredit(), entry.getReceiptNumber().getReceiptBalance(entry.getBalance()));
    }

    private static String chargeType(Charge charge) {
        if (charge instanceof MeterReadingCharge) return "METER_READING";
        if (charge instanceof AdministrativeCharge) return "ADMINISTRATIVE";
        if (charge instanceof PenaltyCharge) return "PENALTY";
        return "OTHER";
    }

    private static String normalizeMobile(String value) {
        if (value == null) return "";
        String digits = value.replaceAll("[^0-9]", "");
        return digits.startsWith("977") && digits.length() == 13 ? digits.substring(3) : digits;
    }

    private static ResponseStatusException invalidLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid customer details");
    }

    private void checkLoginAttempts(String key) {
        long now = System.currentTimeMillis();
        if (loginAttempts.size() > 10_000) {
            loginAttempts.entrySet().removeIf(entry -> entry.getValue().resetAt() <= now);
        }
        LoginAttempts attempts = loginAttempts.compute(key, (ignored, existing) ->
                existing == null || existing.resetAt() <= now
                        ? new LoginAttempts(1, now + LOGIN_WINDOW_MILLIS)
                        : new LoginAttempts(existing.count() + 1, existing.resetAt()));
        if (attempts.count() > MAX_LOGIN_ATTEMPTS) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many login attempts. Please try again later");
        }
    }

    private record LoginAttempts(int count, long resetAt) {
    }
}

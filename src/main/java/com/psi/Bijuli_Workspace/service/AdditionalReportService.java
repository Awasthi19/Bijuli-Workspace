package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.additional_report.GeneralReportWithReceipts;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledChargeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledReceiptDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentMethodReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentRawDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.PaymentMethodEntry;
import com.psi.Bijuli_Workspace.enums.ChargeDisplayType;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeReportRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.PaymentMethodRepository;
import com.psi.Bijuli_Workspace.utils.DateFormatterUtil;

@Service
public class AdditionalReportService {

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private ChargeReportRepository chargeReportRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private VatService vatService;

    private List<CollectorPaymentMethodReportDTO> buildCollectorReport(
            List<CollectorPaymentRawDTO> rawRows) {

        // Build prefix -> name map from DB (single query)
        Map<String, String> prefixToName = paymentMethodRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        pm -> String.valueOf(pm.getPrefix()), // ensure String key
                        pm -> String.valueOf(pm.getName()) // ensure String value
                ));

        // Group raw rows by collector
        Map<String, List<CollectorPaymentRawDTO>> byCollector = rawRows.stream()
                .collect(Collectors.groupingBy(CollectorPaymentRawDTO::getCollector));

        return byCollector.entrySet().stream()
                .map(entry -> {
                    CollectorPaymentMethodReportDTO dto = new CollectorPaymentMethodReportDTO();
                    dto.setCollector(entry.getKey());

                    List<PaymentMethodEntry> methods = entry.getValue().stream()
                            .map(row -> {
                                PaymentMethodEntry pm = new PaymentMethodEntry();
                                pm.setPrefix(row.getPaymentPrefix());
                                pm.setMethodName(prefixToName.getOrDefault(
                                        row.getPaymentPrefix(), row.getPaymentPrefix()));
                                pm.setAmount(row.getAmount());
                                pm.setMinReceipt(row.getMinReceipt());
                                pm.setMaxReceipt(row.getMaxReceipt());
                                return pm;
                            })
                            .collect(Collectors.toList());

                    dto.setPaymentMethods(methods);
                    dto.setTotalAmount(methods.stream()
                            .map(PaymentMethodEntry::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));

                    return dto;
                })
                .sorted(Comparator.comparing(CollectorPaymentMethodReportDTO::getCollector))
                .collect(Collectors.toList());
    }

    /**
     * Generate a report of all paid bills within a date range
     * 
     * @param startDate Start date of the range
     * @param endDate   End date of the range
     * @return GeneralReportWithReceipts containing list of paid bills
     */
    @Transactional(readOnly = true)
    public GeneralReportWithReceipts getGeneralReportWithReceipts(
            LocalDate startDate,
            LocalDate endDate) {

        // Convert LocalDate to LocalDateTime (start of day and end of day)
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59, 59);

        // Fetch all payment ledger entries in the date range
        List<LedgerEntry> paymentLedgerEntries = ledgerEntryRepository
                .findPaymentLedgerEntriesByReceiptInRange(start, end);

        // OPTIMIZATION: Fetch all charge payments in bulk to avoid N+1
        List<ChargePayment> allChargePayments = chargePaymentRepository
                .findByReceiptNumberIn(
                        paymentLedgerEntries.stream()
                                .map(LedgerEntry::getReceiptNumber)
                                .toList());

        // Group charge payments by receipt number for quick lookup
        Map<Long, List<ChargePayment>> chargePaymentsByReceipt = allChargePayments.stream()
                .collect(Collectors.groupingBy(cp -> cp.getReceiptNumber().getId()));

        // Build report with all paid bills
        GeneralReportWithReceipts report = new GeneralReportWithReceipts();
        List<PaidBillDTO> paidBills = new ArrayList<>();

        for (LedgerEntry paymentEntry : paymentLedgerEntries) {
            Customer customer = paymentEntry.getCustomer();

            // Get charge payments from in-memory map instead of database query
            List<ChargePayment> chargePayments = chargePaymentsByReceipt
                    .getOrDefault(paymentEntry.getReceiptNumber().getId(), List.of());

            PaidBillDTO paidBill = buildBasePaidBill(paymentEntry, customer);
            paidBill.setChargePayments(buildChargeRows(chargePayments, paidBill));

            paidBills.add(paidBill);
        }

        report.setPaidBills(paidBills);
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalReceipts(paidBills.size());
        report.setTotalAmount(calculateTotalAmount(paidBills));

        // Fetch additional report data
        List<CollectorPaymentRawDTO> rawRows = chargeReportRepository
                .getCollectorPaymentMethodRaw(startDate, endDate);
        List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport = buildCollectorReport(rawRows);
        List<CancelledChargeDTO> cancelledCharges = chargeReportRepository
                .findChargesInDateRange(startDate, endDate);
        List<CancelledReceiptDTO> cancelledReceipts = chargeReportRepository
                .findCancelledReceipts(startDate, endDate);
        List<IndividualAdminChargesDTO> individualAdministrativeCharges = chargeReportRepository
                .findIndividualAdministrativeCharges(startDate, endDate);

        // Get the discount for the date range
        BigDecimal discountAmount = chargeReportRepository.getDiscountSumAmountByDateBetween(startDate, endDate);

        // Set all report data
        report.setCollectorPaymentMethodReport(collectorPaymentMethodReport);
        report.setCancelledCharges(cancelledCharges);
        report.setCancelledReceipts(cancelledReceipts);
        report.setIndividualAdministrativeCharges(individualAdministrativeCharges);
        report.setDiscountAmount(discountAmount);

        return report;
    }

    // ====================================================================
    // ================== 🔥 HELPER METHODS ===============================
    // ====================================================================

    private PaidBillDTO buildBasePaidBill(LedgerEntry paymentEntry, Customer customer) {
        PaidBillDTO paidBill = new PaidBillDTO();
        paidBill.setReceiptNumber(paymentEntry.getReceiptNumber().getName());
        paidBill.setTotalAmount(paymentEntry.getCredit());
        paidBill.setCustomerId(customer.getId());
        paidBill.setBalanceAfterPayment(paymentEntry.getBalance());
        paidBill.setCustomerName(customer.getCustomersNameEnglish());
        paidBill.setCustomerNo(customer.getCustomerNo());
        paidBill.setMobileNumber(customer.getMobileNumber());
        paidBill.setAddress(customer.getAddressEnglish());
        paidBill.setReceivedBy(paymentEntry.getEntryBy());
        paidBill.setPaymentDate(
                DateFormatterUtil.formatToBSWithTime(paymentEntry.getDate()));
        paidBill.setType("NORMAL");
        return paidBill;
    }

    private List<ChargePaymentDTO> buildChargeRows(List<ChargePayment> chargePayments, PaidBillDTO paidBill) {

        List<ChargePaymentDTO> rows = new ArrayList<>();
        Map<ChargeDisplayType, BigDecimal> aggregation = new LinkedHashMap<>();
        Map<ChargeDisplayType, BigDecimal> vatAggregation = new LinkedHashMap<>();
        Map<ChargeDisplayType, BigDecimal> taxableAggregation = new LinkedHashMap<>();
        BigDecimal totalTaxable = BigDecimal.ZERO;
        BigDecimal totalVat = BigDecimal.ZERO;

        for (ChargePayment cp : chargePayments) {

            Charge charge = cp.getCharge();
            ChargeDisplayType type = resolveDisplayType(charge);
            VatService.PaymentTaxBreakdown taxBreakdown = vatService.paymentTaxBreakdownOf(charge, cp.getAmount());
            totalTaxable = totalTaxable.add(taxBreakdown.taxableAmount());
            totalVat = totalVat.add(taxBreakdown.vatAmount());

            // ✅ Aggregate ALL charge types
            boolean shouldAggregate = type == ChargeDisplayType.METER_READING ||
                    type == ChargeDisplayType.ADMINISTRATIVE ||
                    type == ChargeDisplayType.PENALTY;

            if (shouldAggregate) {
                aggregation.merge(type, cp.getAmount(), BigDecimal::add);
                if (charge instanceof MeterReadingCharge) {
                    if (taxBreakdown.vatAmount().compareTo(BigDecimal.ZERO) > 0) {
                        vatAggregation.merge(type, taxBreakdown.vatAmount(), BigDecimal::add);
                        taxableAggregation.merge(type, taxBreakdown.taxableAmount(), BigDecimal::add);
                    }
                }
                continue;
            }

            // ❌ NOT aggregated → per charge row (only for OTHER types)
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(charge.getId());
            applyTaxBreakdown(dto, cp.getAmount(), taxBreakdown);
            dto.setChargeDescription("अन्य शुल्क");
            rows.add(dto);
        }

        // ✅ Add aggregated rows (only 3 types will appear here)
        aggregation.forEach((type, amount) -> {
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(null);
            dto.setChargeDescription(displayLabel(type));
            BigDecimal taxable = taxableAggregation.getOrDefault(type, BigDecimal.ZERO);
            BigDecimal vat = vatAggregation.getOrDefault(type, BigDecimal.ZERO);
            applyTaxBreakdown(dto, amount,
                    new VatService.PaymentTaxBreakdown(taxable, vat,
                            amount.subtract(taxable).subtract(vat), null));
            rows.add(dto);
        });

        setTaxSummary(paidBill, totalTaxable, totalVat);

        return rows;
    }

    private void applyTaxBreakdown(ChargePaymentDTO dto, BigDecimal amountPaid,
            VatService.PaymentTaxBreakdown taxBreakdown) {
        BigDecimal displayedAmount = toMoney(amountPaid);
        BigDecimal taxableAmount = toMoney(taxBreakdown.taxableAmount());
        BigDecimal vatAmount = toMoney(taxBreakdown.vatAmount());

        dto.setAmountPaid(displayedAmount);
        dto.setTaxableAmount(taxableAmount);
        dto.setVatAmount(vatAmount);
        dto.setVatExemptAmount(displayedAmount.subtract(taxableAmount).subtract(vatAmount));
        if (vatAmount.compareTo(BigDecimal.ZERO) > 0) {
            dto.setVatPercent(taxBreakdown.vatPercent());
        }
    }

    private void setTaxSummary(PaidBillDTO paidBill, BigDecimal totalTaxable, BigDecimal totalVat) {
        BigDecimal taxableAmount = toMoney(totalTaxable);
        BigDecimal vatAmount = toMoney(totalVat);
        BigDecimal totalAmount = toMoney(paidBill.getTotalAmount());

        paidBill.setTotalTaxableAmount(taxableAmount);
        paidBill.setTotalVatAmount(vatAmount);
        paidBill.setTotalVatExemptAmount(totalAmount.subtract(taxableAmount).subtract(vatAmount));
        paidBill.setType(vatAmount.compareTo(BigDecimal.ZERO) > 0 ? "VAT" : "NORMAL");
    }

    private BigDecimal toMoney(BigDecimal amount) {
        return (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
    }

    private ChargeDisplayType resolveDisplayType(Charge charge) {

        // ✅ ALL penalties aggregated together
        if (charge instanceof PenaltyCharge) {
            return ChargeDisplayType.PENALTY;
        }

        // ✅ ALL meter reading charges aggregated together
        if (charge instanceof MeterReadingCharge) {
            return ChargeDisplayType.METER_READING;
        }

        // ✅ ALL administrative charges aggregated together
        if (charge instanceof AdministrativeCharge) {
            return ChargeDisplayType.ADMINISTRATIVE;
        }

        return ChargeDisplayType.OTHER;
    }

    private String displayLabel(ChargeDisplayType type) {
        return switch (type) {
            case METER_READING -> "विद्युत महसुल";
            case ADMINISTRATIVE -> "विविध शुल्क";
            case PENALTY -> "जरिवाना";
            default -> "अन्य शुल्क";
        };
    }

    private BigDecimal calculateTotalAmount(List<PaidBillDTO> paidBills) {
        return paidBills.stream()
                .map(PaidBillDTO::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

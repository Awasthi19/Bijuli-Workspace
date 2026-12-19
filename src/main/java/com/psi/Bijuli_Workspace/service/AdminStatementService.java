package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.psi.Bijuli_Workspace.dto.reportdto.AdminStatementDtos.Statement;
import com.psi.Bijuli_Workspace.dto.reportdto.AdminStatementDtos.StatementRow;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.utils.ChargeDescriptionFormatter;
import com.psi.Bijuli_Workspace.utils.DateFormatterUtil;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class AdminStatementService {
    private final LedgerEntryRepository ledgerEntries;
    private final ChargePaymentRepository chargePayments;
    private final ChargeRepository charges;
    private final LedgerUtils ledgerUtils;

    public AdminStatementService(LedgerEntryRepository ledgerEntries,
            ChargePaymentRepository chargePayments, ChargeRepository charges,
            LedgerUtils ledgerUtils) {
        this.ledgerEntries = ledgerEntries;
        this.chargePayments = chargePayments;
        this.charges = charges;
        this.ledgerUtils = ledgerUtils;
    }

    @Transactional(readOnly = true)
    public Statement statement(Long customerId, int page, int size,
            LocalDate startDate, LocalDate endDate) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page or size");
        }
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "startDate must be on or before endDate");
        }

        LocalDateTime startDateTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate == null ? null : endDate.atTime(LocalTime.MAX);
        Page<LedgerEntry> receipts = findReceiptEntries(customerId, startDateTime, endDateTime,
                PageRequest.of(page, size));

        List<ReceiptNumber> receiptNumbers = receipts.getContent().stream()
                .map(LedgerEntry::getReceiptNumber).toList();
        Map<Long, List<ChargePayment>> paymentsByReceipt = new HashMap<>();
        if (!receiptNumbers.isEmpty()) {
            for (ChargePayment payment : chargePayments.findByReceiptNumberIn(receiptNumbers)) {
                if (!payment.isCancelled()) {
                    paymentsByReceipt.computeIfAbsent(payment.getReceiptNumber().getId(),
                            ignored -> new ArrayList<>()).add(payment);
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

        for (Charge charge : findUnpaidCharges(customerId, startDateTime, endDateTime)) {
            BigDecimal unpaidAmount = charge.getAmount().subtract(chargePayments.sumPaidAmount(charge.getId()));
            if (unpaidAmount.signum() <= 0) {
                continue;
            }

            String paymentDate = DateFormatterUtil.formatToBSWithTime(charge.getCreatedDate());
            rows.add(new StatementRow("UNPAID_CHARGE", null, null, paymentDate, charge.getId(),
                    chargeType(charge), ChargeDescriptionFormatter.format(charge), unpaidAmount));

            if (charge.isPenaltyApplicable()) {
                BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);
                if (penalty.signum() > 0) {
                    rows.add(new StatementRow("UNPAID_PENALTY", null, null, paymentDate, charge.getId(),
                            "PENALTY", ChargeDescriptionFormatter.formatPenalty(charge), penalty));
                }
            }
        }

        return new Statement(page, size, receipts.getTotalElements(), receipts.getTotalPages(),
                receipts.hasNext(), rows);
    }

    private Page<LedgerEntry> findReceiptEntries(Long customerId, LocalDateTime startDate,
            LocalDateTime endDate, PageRequest pageable) {
        if (startDate != null && endDate != null) {
            return ledgerEntries.findCustomerReceiptEntriesByDateBetween(
                    customerId, startDate, endDate, pageable);
        }
        if (startDate != null) {
            return ledgerEntries.findCustomerReceiptEntriesByDateGreaterThanEqual(
                    customerId, startDate, pageable);
        }
        if (endDate != null) {
            return ledgerEntries.findCustomerReceiptEntriesByDateLessThanEqual(
                    customerId, endDate, pageable);
        }
        return ledgerEntries.findCustomerReceiptEntries(customerId, pageable);
    }

    private List<Charge> findUnpaidCharges(Long customerId, LocalDateTime startDate,
            LocalDateTime endDate) {
        if (startDate != null && endDate != null) {
            return charges.findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateBetweenOrderByIdAsc(
                    customerId, startDate, endDate);
        }
        if (startDate != null) {
            return charges.findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateGreaterThanEqualOrderByIdAsc(
                    customerId, startDate);
        }
        if (endDate != null) {
            return charges.findByCustomerIdAndPaidFalseAndCancelledFalseAndCreatedDateLessThanEqualOrderByIdAsc(
                    customerId, endDate);
        }
        return charges.findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);
    }

    private static StatementRow paidChargeRow(LedgerEntry entry, ChargePayment payment) {
        Charge charge = payment.getCharge();
        return new StatementRow("PAID_CHARGE", entry.getReceiptNumber().getId(),
                entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()),
                charge.getId(), chargeType(charge), ChargeDescriptionFormatter.format(charge),
                payment.getAmount());
    }

    private static List<StatementRow> receiptLines(LedgerEntry entry, List<ChargePayment> payments) {
        List<StatementRow> rows = new ArrayList<>(payments.stream()
                .sorted(Comparator.comparing(ChargePayment::getId))
                .map(payment -> paidChargeRow(entry, payment)).toList());
        BigDecimal allocated = payments.stream().map(ChargePayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (entry.getCredit().compareTo(allocated) > 0) {
            rows.add(new StatementRow("ADVANCE_CREDIT", entry.getReceiptNumber().getId(),
                    entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()), null,
                    null, "Advance credit", entry.getCredit().subtract(allocated)));
        }
        return rows;
    }

    private static StatementRow receiptRow(LedgerEntry entry) {
        return new StatementRow("RECEIPT", entry.getReceiptNumber().getId(),
                entry.getReceiptNumber().getName(), DateFormatterUtil.formatToBSWithTime(entry.getDate()), null,
                null, null, entry.getCredit());
    }

    private static String chargeType(Charge charge) {
        if (charge instanceof MeterReadingCharge) return "METER_READING";
        if (charge instanceof AdministrativeCharge) return "ADMINISTRATIVE";
        if (charge instanceof PenaltyCharge) return "PENALTY";
        return "OTHER";
    }
}

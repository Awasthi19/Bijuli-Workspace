package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.dto.CreditNoteResponse;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.PenaltyChargeRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class CancellationService {

    public static class ActiveDiscountAllocationException extends IllegalStateException {
        public ActiveDiscountAllocationException(Long discountId) {
            super("Cancel discount " + discountId + " before cancelling this charge");
        }
    }

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private PenaltyChargeRepository penaltyChargeRepository;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private AuditTrailService auditTrailService;

    @Autowired
    private CreditNoteService creditNoteService;

    @Transactional
    public String cancelCharge(Long chargeId, String cancelledBy) {

        Charge charge = chargeRepository.findByIdForUpdate(chargeId)
                .orElseThrow(() -> new RuntimeException("Charge not found with ID: " + chargeId));

        // A repeated request must not create a second ledger reversal.
        if (charge.isCancelled()) {
            throw new IllegalStateException("Charge is already cancelled: " + chargeId);
        }

        List<ChargePayment> discountAllocations = chargePaymentRepository
                .findActiveDiscountAllocationsOnCharge(chargeId);
        if (!discountAllocations.isEmpty()) {
            Long discountId = discountAllocations.get(0).getDiscount().getId();
            throw new ActiveDiscountAllocationException(discountId);
        }

        // A synchronized/exported invoice is reversed through a credit note.
        // The charge is cancelled locally, but the original invoice itself is
        // not marked invoice_cancelled; the credit note is its reversal.
        if (charge instanceof MeterReadingCharge invoice && (invoice.isSynced() || invoice.isExported())) {
            CreditNoteResponse creditNote = creditNoteService.createForCancellation(invoice, cancelledBy);
            markCancelled(charge);
            chargeRepository.save(charge);
            Customer auditCustomer = invoice.getCustomer();
            auditTrailService.record(AuditAction.INVOICE_CANCELLED, cancelledBy, invoice.getInvoiceNumber(),
                    invoice.getAmount(), auditCustomer == null ? null : auditCustomer.getCustomersNameEnglish(),
                    auditCustomer == null ? null : auditCustomer.getPanNumber(),
                    auditCustomer == null ? null : auditCustomer.getCustomerNo());
            return creditNote.creditNoteNumber();
        }

        // ✅ BUSINESS RULE: Cannot cancel paid charges
        if (charge.isPaid()) {
            throw new IllegalStateException(
                    "Cannot cancel a paid charge. Please refund the payment first.");
        }

        // BUSINESS RULE: Cannot cancel if any payments with receipt number exist
        List<ChargePayment> payments = chargePaymentRepository.findByChargeId(chargeId);
        List<ChargePayment> paymentsWithReceipt = payments.stream()
                .filter(cp -> !cp.isCancelled() && cp.getReceiptNumber() != null)
                .toList();

        if (!paymentsWithReceipt.isEmpty()) {
            String receiptNumbers = paymentsWithReceipt.stream()
                    .map(cp -> cp.getReceiptNumber().getName())
                    .distinct()
                    .collect(Collectors.joining(", "));

            throw new IllegalStateException(
                    "Cannot cancel charge with receipt-based payments. " +
                            "Please cancel these payment receipts first: " + receiptNumbers);
        }

        Customer customer = charge.getCustomer();

        /*
         * ----------------------------------
         * Cancel charge payments
         * ----------------------------------
         */
        BigDecimal paidChargeAmount = BigDecimal.ZERO;

        List<ChargePayment> chargePayments = chargePaymentRepository.findByChargeId(charge.getId());

        for (ChargePayment cp : chargePayments) {
            if (!cp.isCancelled()) {
                paidChargeAmount = paidChargeAmount.add(cp.getAmount());
                cp.setCancelled(true);
                chargePaymentRepository.save(cp);
            }
        }

        /*
         * ----------------------------------
         * Cancel penalties & penalty payments
         * ----------------------------------
         */
        BigDecimal totalPenaltyAmount = BigDecimal.ZERO;

        List<PenaltyCharge> penalties = penaltyChargeRepository.findBySourceCharge(charge);

        for (PenaltyCharge penalty : penalties) {
            if (penalty.isCancelled()) {
                continue;
            }

            totalPenaltyAmount = totalPenaltyAmount.add(penalty.getAmount());

            List<ChargePayment> penaltyPayments = chargePaymentRepository.findByChargeId(penalty.getId());

            for (ChargePayment pp : penaltyPayments) {
                if (pp.isCancelled()) {
                    continue;
                }
                pp.setCancelled(true);
                chargePaymentRepository.save(pp);
            }

            penalty.setCancelled(true);
            penaltyChargeRepository.save(penalty);
        }

        /*
         * ----------------------------------
         * Cancel main charge
         * ----------------------------------
         */
        markCancelled(charge);
        if (charge instanceof MeterReadingCharge invoice) {
            invoice.setInvoiceCancelled(true);
        }
        charge.setPaid(false);
        charge.setPaidDate(null);
        chargeRepository.save(charge);

        /*
         * ----------------------------------
         * Ledger correction — FULL NEUTRALIZATION
         * ----------------------------------
         */

        BigDecimal totalChargeImpact = charge.getAmount().add(totalPenaltyAmount);

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);

        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(customer);
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setEntryBy(cancelledBy);

        /*
         * IMPORTANT:
         * Credit = charge neutralization
         * Debit = ZERO (we are not refunding cash)
         */
        reversalEntry.setDebit(BigDecimal.ZERO);
        reversalEntry.setCredit(totalChargeImpact);
        reversalEntry.setCharge(charge);

        reversalEntry.setBalance(
                currentBalance.subtract(totalChargeImpact));

        ledgerEntryRepository.save(reversalEntry);
        Customer auditCustomer = charge.getCustomer();
        auditTrailService.record(AuditAction.INVOICE_CANCELLED, cancelledBy, invoiceNumber(charge),
                charge.getAmount(), auditCustomer == null ? null : auditCustomer.getCustomersNameEnglish(),
                auditCustomer == null ? null : auditCustomer.getPanNumber(),
                auditCustomer == null ? null : auditCustomer.getCustomerNo());
        return null;
    }

    private void markCancelled(Charge charge) {
        charge.setCancelled(true);
        charge.setCancelledDate(LocalDateTime.now());
    }

    private String invoiceNumber(Charge charge) {
        return charge instanceof MeterReadingCharge invoice ? invoice.getInvoiceNumber() : null;
    }

    /**
     * Cancel a payment (receipt-based)
     */
    @Transactional
    public void cancelPayment(String receiptNumber, String cancelledBy) {

        ReceiptNumber receiptNumberObj = receiptNumberRepository.findByName(receiptNumber);

        if (receiptNumberObj == null) {
            throw new RuntimeException(
                    "Receipt number not found: " + receiptNumber);
        }

        if (receiptNumberObj.isCancelled()) {
            throw new IllegalStateException(
                    "Receipt is already cancelled: " + receiptNumber);
        }

        receiptNumberObj.setCancelled(true);
        receiptNumberObj.setCancelledDate(LocalDateTime.now());
        receiptNumberRepository.save(receiptNumberObj);

        LedgerEntry originalEntry = ledgerEntryRepository
                .findPaymentByReceiptNumber(receiptNumberObj)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        BigDecimal paymentAmount = originalEntry.getCredit();

        if (paymentAmount == null
                || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid payment amount");
        }

        /*
         * --------------------
         * Cancel charge payments
         * --------------------
         */
        List<Charge> affectedCharges = new ArrayList<>();

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj)
                .stream()
                .filter(cp -> !cp.isCancelled())
                .toList();

        for (ChargePayment cp : chargePayments) {

            Charge charge = cp.getCharge();
            if (!affectedCharges.contains(charge)) {
                affectedCharges.add(charge);
            }

            cp.setCancelled(true);
            chargePaymentRepository.save(cp);

            charge.setPaid(false);
            charge.setPaidDate(null);
            chargeRepository.save(charge);
        }

        /*
         * --------------------
         * Cancel penalties
         * --------------------
         */
        BigDecimal totalPenaltyAmount = BigDecimal.ZERO;
        List<PenaltyCharge> penaltiesToCancel = new ArrayList<>();

        for (Charge charge : affectedCharges) {

            if (!charge.isPenaltyApplicable()) {
                continue;
            }

            List<PenaltyCharge> penalties = penaltyChargeRepository
                    .findByReceiptNumberAndSourceCharge(
                            receiptNumberObj,
                            charge);

            for (PenaltyCharge penalty : penalties) {
                if (penalty.isCancelled()) {
                    continue;
                }
                totalPenaltyAmount = totalPenaltyAmount.add(penalty.getAmount());
                penaltiesToCancel.add(penalty);
            }
        }

        for (PenaltyCharge penalty : penaltiesToCancel) {

            List<ChargePayment> penaltyPayments = chargePaymentRepository.findByChargeId(penalty.getId());

            for (ChargePayment pp : penaltyPayments) {
                if (pp.isCancelled()) {
                    continue;
                }
                pp.setCancelled(true);
                chargePaymentRepository.save(pp);
            }

            penalty.setCancelled(true);
            penaltyChargeRepository.save(penalty);
        }

        /*
         * --------------------
         * Ledger reversal
         * --------------------
         */
        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(
                originalEntry.getCustomer());

        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(originalEntry.getCustomer());
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDebit(paymentAmount);
        reversalEntry.setCredit(totalPenaltyAmount);
        reversalEntry.setBalance(
                currentBalance
                        .add(paymentAmount)
                        .subtract(totalPenaltyAmount));
        reversalEntry.setEntryBy(cancelledBy);
        reversalEntry.setReceiptNumber(receiptNumberObj);

        ledgerEntryRepository.save(reversalEntry);
    }
}

package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class CancellationService {

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Transactional
    public void cancelCharge(Long chargeId, String cancelledBy) {
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Charge not found with ID: " + chargeId));

        Customer customer = charge.getCustomer();
        BigDecimal chargeAmount = charge.getAmount();
        List<ChargePayment> payments = new ArrayList<>(charge.getPayments());

        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(customer);
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDescription("Cancelled: " + charge.getDescription());
        reversalEntry.setDebit(BigDecimal.ZERO);
        reversalEntry.setCredit(chargeAmount);
        reversalEntry.setEntryBy(cancelledBy);

        StringBuilder remarksBuilder = new StringBuilder("Charge #" + chargeId + " cancelled. ");
        if (!payments.isEmpty()) {
            remarksBuilder.append("Related payments: ");
            for (ChargePayment payment : payments) {
                remarksBuilder.append("Receipt #")
                        .append(payment.getReceiptNumber() != null ? payment.getReceiptNumber() : "N/A")
                        .append(" (").append(payment.getAmount()).append("), ");
            }
            remarksBuilder.setLength(remarksBuilder.length() - 2);
        }
        reversalEntry.setRemarks(remarksBuilder.toString());

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);
        reversalEntry.setBalance(currentBalance.subtract(chargeAmount));

        ledgerEntryRepository.save(reversalEntry);
        chargeRepository.delete(charge);

        System.out.println("Charge #" + chargeId + " cancelled by " + cancelledBy +
                ". Amount: " + chargeAmount + ", Paid: " + charge.getTotalPaid());
    }

    @Transactional
    public void refundCharge(Long customerId, BigDecimal refundAmount, String refundedBy) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        BigDecimal customerBalance = ledgerUtils.calculateCustomerBalance(customer);

        if (customerBalance.compareTo(BigDecimal.ZERO) >= 0) {
            throw new RuntimeException("Customer has an outstanding balance");
        }

        if (refundAmount.compareTo(customerBalance.abs()) > 0) {
            throw new RuntimeException("Refund amount is greater than the balance");
        }

        LedgerEntry refundEntry = new LedgerEntry();
        refundEntry.setCustomer(customer);
        refundEntry.setDate(LocalDateTime.now());
        refundEntry.setDescription("Refund");
        refundEntry.setDebit(refundAmount);
        refundEntry.setCredit(BigDecimal.ZERO);
        refundEntry.setEntryBy(refundedBy);
        refundEntry.setBalance(customerBalance.add(refundAmount));

        ledgerEntryRepository.save(refundEntry);
    }

    @Transactional
    public void cancelPayment(String receiptNumber, String cancelledBy) {
        LedgerEntry originalEntry = ledgerEntryRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new RuntimeException("Payment not found with receipt number: " + receiptNumber));

        BigDecimal paymentAmount = originalEntry.getCredit();
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid payment amount for receipt number: " + receiptNumber);
        }

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumber);
        for (ChargePayment cp : chargePayments) {
            Charge charge = cp.getCharge();
            charge.getPayments().remove(cp);
            if (!charge.isFullyPaid()) {
                charge.setPaid(false);
                charge.setPaidDate(null);
            }
        }

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(originalEntry.getCustomer());

        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(originalEntry.getCustomer());
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDescription("Cancelled Payment: " + originalEntry.getDescription());
        reversalEntry.setDebit(paymentAmount);
        reversalEntry.setCredit(BigDecimal.ZERO);
        reversalEntry.setBalance(currentBalance.add(paymentAmount));
        reversalEntry.setEntryBy(cancelledBy);
        reversalEntry.setRemarks("Cancelled payment with receipt number " + receiptNumber);

        ledgerEntryRepository.save(reversalEntry);
    }
}

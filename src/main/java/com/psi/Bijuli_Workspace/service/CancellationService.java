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
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.PenaltyChargeRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;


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
    private PenaltyChargeRepository penaltyChargeRepository;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;



    @Transactional
    public void cancelCharge(Long chargeId, String cancelledBy) {
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Charge not found with ID: " + chargeId));
    
        Customer customer = charge.getCustomer();
        BigDecimal chargeAmount = charge.getAmount();
        BigDecimal totalPenaltyAmount = BigDecimal.ZERO;
    
        // Handle penalty charges first if this is a meter reading charge
        if (charge instanceof MeterReadingCharge) {
            MeterReadingCharge mrc = (MeterReadingCharge) charge;
            List<PenaltyCharge> penalties = penaltyChargeRepository.findByMeterReadingCharge(mrc);
            
            for (PenaltyCharge penalty : penalties) {
                totalPenaltyAmount = totalPenaltyAmount.add(penalty.getAmount());

                // Delete all payments for this penalty
                List<ChargePayment> penaltyPayments = chargePaymentRepository.findByChargeId(penalty.getId());
                // set the payments to be cancelled = true
                for (ChargePayment payment : penaltyPayments) {
                    payment.setCancelled(true);
                    chargePaymentRepository.save(payment);
                }
                
                // set the penalty charge to cancelled
                penalty.setCancelled(true);
                penaltyChargeRepository.save(penalty);
                
            }
        }

        // set all payments for this charge to cancelled = true
        List<ChargePayment> payments = charge.getPayments();
        for (ChargePayment payment : payments) {
            payment.setCancelled(true);
            chargePaymentRepository.save(payment);
        }
        // set the charge to cancelled
        charge.setCancelled(true);
        charge.setCancelledDate(LocalDateTime.now());
        chargeRepository.save(charge);
    
        // Create a reversal entry to maintain correct balance
        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(customer);
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setEntryBy(cancelledBy);
        reversalEntry.setDebit(BigDecimal.ZERO);
        
        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);
        BigDecimal totalAmount = chargeAmount.add(totalPenaltyAmount);
        reversalEntry.setBalance(currentBalance.subtract(totalAmount));
        reversalEntry.setCredit(totalAmount);
        
        // Save the reversal entry
        ledgerEntryRepository.save(reversalEntry);
    
        System.out.println("Charge #" + chargeId + " cancelled and deleted by " + cancelledBy +
                ". Amount: " + chargeAmount + ", Penalty: " + totalPenaltyAmount);
    }

    @Transactional
    public void cancelPayment(String receiptNumber, String cancelledBy) {
        ReceiptNumber receiptNumberObj = receiptNumberRepository.findByName(receiptNumber);
        if (receiptNumberObj == null) {
            throw new RuntimeException("Receipt number not found: " + receiptNumber);
        }

        receiptNumberObj.setCancelled(true);
        receiptNumberObj.setCancelledDate(LocalDateTime.now());
        receiptNumberRepository.save(receiptNumberObj);

        LedgerEntry originalEntry = ledgerEntryRepository.findPaymentByReceiptNumber(receiptNumberObj)
                .orElseThrow(() -> new RuntimeException("Payment not found with receipt number: " + receiptNumber));

        BigDecimal paymentAmount = originalEntry.getCredit();
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid payment amount for receipt number: " + receiptNumber);
        }

        // First, collect all meter reading charges that were part of this payment
        List<MeterReadingCharge> affectedMeterReadingCharges = new ArrayList<>();

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);
        for (ChargePayment cp : chargePayments) {
            Charge charge = cp.getCharge();
            // Check if this is a meter reading charge and add it to our list
            if (charge instanceof MeterReadingCharge) {
                affectedMeterReadingCharges.add((MeterReadingCharge) charge);
            }
            // Remove the payment from the charge using cancelled = true
            cp.setCancelled(true);
            chargePaymentRepository.save(cp);
            if (!charge.isFullyPaid()) {
                charge.setPaid(false);
                charge.setPaidDate(null);
            }
        }

        
        BigDecimal totalPenaltyAmount = BigDecimal.ZERO;
        List<PenaltyCharge> penaltiesToDelete = new ArrayList<>();

        for (MeterReadingCharge mrc : affectedMeterReadingCharges) {
            List<PenaltyCharge> penalties = penaltyChargeRepository
                .findByReceiptNumberAndMeterReadingCharge(receiptNumberObj, mrc);
            for (PenaltyCharge penalty : penalties) {
                totalPenaltyAmount = totalPenaltyAmount.add(penalty.getAmount()); // Assuming getAmount() exists
                penaltiesToDelete.add(penalty);
            }
        }

        // Delete the penalties after calculating total
        for (PenaltyCharge penalty : penaltiesToDelete) {
            penalty.setCancelled(true);
            penaltyChargeRepository.save(penalty);
        }
        // penaltyChargeRepository.deleteAll(penaltiesToDelete);

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(originalEntry.getCustomer());
        // find receipt number from originalEntry

        // Create a new LedgerEntry for the reversal
        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(originalEntry.getCustomer());
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDebit(paymentAmount);
        reversalEntry.setCredit(totalPenaltyAmount);
        reversalEntry.setBalance(currentBalance.add(paymentAmount).subtract(totalPenaltyAmount));
        reversalEntry.setEntryBy(cancelledBy);
        reversalEntry.setReceiptNumber(receiptNumberObj);

        ledgerEntryRepository.save(reversalEntry);
    }


}

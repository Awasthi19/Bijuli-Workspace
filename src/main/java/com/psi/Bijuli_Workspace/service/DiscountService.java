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
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.DiscountRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class DiscountService {
    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private DiscountRepository discountRepository;

    @Transactional
    public String applyDiscount(Long customerId, BigDecimal discountAmount, String appliedBy, String reason) {
        try {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

            BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);

            // Check if the customer balance is positive and greater than discount amount
            if (currentBalance.compareTo(BigDecimal.ZERO) <= 0) {
                return "Cannot Apply Discount: Customer does not have any outstanding balance to pay";
            }

            if (currentBalance.compareTo(discountAmount) < 0) {
                return "Cannot Apply Discount: Discount amount must be less than or equal to the outstanding balance of "
                        + currentBalance;
            }

            LedgerEntry discountEntry = new LedgerEntry();
            discountEntry.setCustomer(customer);
            discountEntry.setDebit(BigDecimal.ZERO);
            discountEntry.setCredit(discountAmount);
            discountEntry.setBalance(currentBalance.subtract(discountAmount));
            discountEntry.setEntryBy(appliedBy);
            discountEntry.setReceiptNumber(null);
            StringBuilder discountRemarks = new StringBuilder();

            List<Charge> unpaidCharges = chargeRepository
                    .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);
            BigDecimal remainingDiscount = discountAmount;
            List<Charge> newlyCreatedPenalties = new ArrayList<>();

            for (Charge charge : unpaidCharges) {
                if (remainingDiscount.compareTo(BigDecimal.ZERO) <= 0)
                    break;
                BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
                if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                    continue;
                BigDecimal amountToApply = unpaidAmount.min(remainingDiscount);

                if (charge instanceof MeterReadingCharge) {
                    BigDecimal penalty = ledgerUtils.determinePenaltyOnAmount(charge, amountToApply);
                    if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                        PenaltyCharge penaltyCharge = createPenaltyCharge(customerId, penalty,
                                (MeterReadingCharge) charge, null);
                        newlyCreatedPenalties.add(penaltyCharge);
                        discountEntry.setBalance(currentBalance.subtract(discountAmount).add(penalty));
                    }
                }

                ChargePayment cp = new ChargePayment();
                cp.setCharge(charge);
                cp.setAmount(amountToApply);
                cp.setPaidDate(LocalDateTime.now());
                cp.setReceiptNumber(null);
                charge.addPayment(cp);

                if (charge.isFullyPaid()) {
                    charge.setPaid(true);
                    charge.setPaidDate(LocalDateTime.now());
                }

                remainingDiscount = remainingDiscount.subtract(amountToApply);
                discountRemarks.append("Applied discount to Charge #").append(charge.getId()).append(" (")
                        .append(amountToApply)
                        .append("), ");
            }

            for (Charge penaltyCharge : newlyCreatedPenalties) {
                if (remainingDiscount.compareTo(BigDecimal.ZERO) <= 0)
                    break;

                BigDecimal unpaidAmount = penaltyCharge.getAmount().subtract(penaltyCharge.getTotalPaid());
                BigDecimal amountToApply = unpaidAmount.min(remainingDiscount);
                ChargePayment cp = new ChargePayment();
                cp.setCharge(penaltyCharge);
                cp.setAmount(amountToApply);
                cp.setPaidDate(LocalDateTime.now());
                cp.setReceiptNumber(null);
                penaltyCharge.addPayment(cp);

                if (penaltyCharge.isFullyPaid()) {
                    penaltyCharge.setPaid(true);
                    penaltyCharge.setPaidDate(LocalDateTime.now());
                }

                remainingDiscount = remainingDiscount.subtract(amountToApply);
                discountRemarks.append("Applied discount to Penalty Charge #").append(penaltyCharge.getId())
                        .append(" (")
                        .append(amountToApply).append("), ");
            }

            discountEntry.setDate(LocalDateTime.now().plusSeconds(5));

            ledgerEntryRepository.save(discountEntry);
            // Create and save Discount entity
            Discount discount = new Discount();
            discount.setAmount(discountAmount);
            discount.setDate(LocalDateTime.now());
            discount.setReason(reason);
            discount.setLedgerEntry(discountEntry);
            discountRepository.save(discount);

            chargeRepository.saveAll(unpaidCharges);
            chargeRepository.saveAll(newlyCreatedPenalties);

            if (remainingDiscount.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println("Remaining discount " + remainingDiscount + " recorded as advance discount");
            }

            return "Success";
        } catch (Exception e) {
            return "Failed";
        }
    }

    private PenaltyCharge createPenaltyCharge(Long customerId, BigDecimal penalty,
            MeterReadingCharge meterReadingCharge, ReceiptNumber receiptNumber) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
        System.out.println("Penalty charge created for customer: " + customer.getCustomersNameEnglish()
                + " with penalty: " + penalty);
        PenaltyCharge penaltyCharge = new PenaltyCharge();
        penaltyCharge.setCustomer(customer);
        penaltyCharge.setAmount(penalty);
        penaltyCharge.setReceiptNumber(receiptNumber);
        penaltyCharge.setMeterReadingCharge(meterReadingCharge);

        chargeRepository.save(penaltyCharge);
        ledgerUtils.addChargeToLedger(penaltyCharge, "System");
        return penaltyCharge;
    }
}

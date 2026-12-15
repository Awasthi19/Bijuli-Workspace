package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.DiscountResponseDTO;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.DiscountRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.PenaltyChargeRepository;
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

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private PenaltyChargeRepository penaltyChargeRepository;

    @Transactional
    public String applyDiscount(
            Long customerId,
            BigDecimal discountAmount,
            String appliedBy,
            String reason) {

        if (customerId == null || discountAmount == null || discountAmount.signum() <= 0) {
            return "Customer and a positive discount amount are required";
        }

            // 1️⃣ Fetch customer
            Customer customer = customerRepository.findById(customerId).orElse(null);
            if (customer == null) {
                return "Customer not found with ID: " + customerId;
            }

            // 2️⃣ Calculate current balance
            BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);

            if (currentBalance.compareTo(BigDecimal.ZERO) <= 0) {
                return "Cannot Apply Discount: No outstanding balance";
            }

            if (discountAmount.compareTo(currentBalance) > 0) {
                return "Cannot Apply Discount: Discount amount exceeds outstanding balance";
            }

            // 3️⃣ Create ledger entry (NO receipt for discount)
            LedgerEntry discountEntry = new LedgerEntry();
            discountEntry.setCustomer(customer);
            discountEntry.setDebit(BigDecimal.ZERO);
            discountEntry.setCredit(discountAmount);
            discountEntry.setEntryBy(appliedBy);
            discountEntry.setReceiptNumber(null);

            BigDecimal remainingDiscount = discountAmount;
            BigDecimal totalPenalty = BigDecimal.ZERO;

            List<Charge> unpaidCharges = chargeRepository
                    .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

            List<PenaltyCharge> newlyCreatedPenalties = new ArrayList<>();
            List<ChargePayment> allocations = new ArrayList<>();

            // 4️⃣ Apply discount to unpaid charges (FIFO)
            for (Charge charge : unpaidCharges) {
                if (remainingDiscount.compareTo(BigDecimal.ZERO) <= 0)
                    break;

                BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());

                BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

                if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                    continue;

                BigDecimal amountToApply = unpaidAmount.min(remainingDiscount);

                // Ensure charge is flushed BEFORE penalty creation
                chargeRepository.saveAndFlush(charge);

                // SAME penalty logic as PaymentService
                if (charge.isPenaltyApplicable()) {
                    BigDecimal penalty = ledgerUtils.calculatePenaltyForCharge(charge, amountToApply);

                    if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                        PenaltyCharge penaltyCharge = createPenaltyCharge(
                                customerId,
                                penalty,
                                charge,
                                null);

                        newlyCreatedPenalties.add(penaltyCharge);
                        totalPenalty = totalPenalty.add(penalty);
                    }
                }

                ChargePayment cp = new ChargePayment();
                cp.setCharge(charge);
                cp.setAmount(amountToApply);
                cp.setPaidDate(LocalDateTime.now());
                cp.setReceiptNumber(null);

                charge.addPayment(cp);
                allocations.add(cp);

                BigDecimal newTotalPaid = totalPaid.add(amountToApply);

                if (newTotalPaid.compareTo(charge.getAmount()) >= 0) {
                    charge.setPaid(true);
                    charge.setPaidDate(LocalDateTime.now());
                }

                remainingDiscount = remainingDiscount.subtract(amountToApply);
            }

            // 5️⃣ Apply remaining discount to penalty charges
            for (Charge penaltyCharge : newlyCreatedPenalties) {
                if (remainingDiscount.compareTo(BigDecimal.ZERO) <= 0)
                    break;

                BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(penaltyCharge.getId());

                BigDecimal unpaidAmount = penaltyCharge.getAmount().subtract(totalPaid);

                BigDecimal amountToApply = unpaidAmount.min(remainingDiscount);

                ChargePayment cp = new ChargePayment();
                cp.setCharge(penaltyCharge);
                cp.setAmount(amountToApply);
                cp.setPaidDate(LocalDateTime.now());
                cp.setReceiptNumber(null);

                penaltyCharge.addPayment(cp);
                allocations.add(cp);

                BigDecimal newTotalPaid = totalPaid.add(amountToApply);

                if (newTotalPaid.compareTo(penaltyCharge.getAmount()) >= 0) {
                    penaltyCharge.setPaid(true);
                    penaltyCharge.setPaidDate(LocalDateTime.now());
                }

                remainingDiscount = remainingDiscount.subtract(amountToApply);
            }

            // 6️⃣ Set final balance ONCE (same as PaymentService)
            discountEntry.setBalance(
                    currentBalance.subtract(discountAmount).add(totalPenalty));
            discountEntry.setDate(LocalDateTime.now().plusSeconds(2));

            ledgerEntryRepository.save(discountEntry);

            // 7️⃣ Save discount record
            Discount discount = new Discount();
            discount.setAmount(discountAmount);
            discount.setReason(reason);
            discount.setDate(LocalDateTime.now());
            discount.setLedgerEntry(discountEntry);
            discount.setAllocationTracking(true);

            discountRepository.save(discount);

            allocations.forEach(cp -> cp.setDiscount(discount));
            newlyCreatedPenalties.forEach(penalty -> penalty.setDiscount(discount));

            chargeRepository.saveAll(unpaidCharges);
            chargeRepository.saveAll(newlyCreatedPenalties);
            chargePaymentRepository.saveAll(allocations);

            if (remainingDiscount.compareTo(BigDecimal.ZERO) > 0) {
                System.out.println(
                        "Remaining discount " + remainingDiscount + " recorded as advance discount");
            }

            return "Success";

    }

    /** Reverse one tracked discount without changing its original ledger entry. */
    @Transactional
    public Discount cancelDiscount(Long discountId, String cancelledBy, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A cancellation reason is required");
        }
        Discount discount = discountRepository.findByIdForUpdate(discountId)
                .orElseThrow(() -> new NoSuchElementException("Discount not found: " + discountId));
        if (discount.getCancelledAt() != null) {
            throw new IllegalStateException("Discount is already cancelled: " + discountId);
        }
        if (!discount.isAllocationTracking()) {
            throw new IllegalStateException("This older discount needs a reviewed manual correction");
        }

        Customer customer = discount.getLedgerEntry().getCustomer();
        // Advance payments made after the discount can contain its credit, but older
        // payments do not record their source. Do not guess which credit funded them.
        if (chargePaymentRepository.hasUnattributedAdvancePaymentAfter(
                customer.getId(), discount.getDate())) {
            throw new IllegalStateException("Later advance allocations need a reviewed manual correction");
        }

        List<ChargePayment> allocations = chargePaymentRepository.findByDiscount(discount);
        List<PenaltyCharge> penalties = penaltyChargeRepository.findByDiscount(discount);
        for (PenaltyCharge penalty : penalties) {
            if (penalty.isCancelled()) {
                continue;
            }
            boolean hasOtherPayment = chargePaymentRepository.findByChargeId(penalty.getId()).stream()
                    .anyMatch(cp -> !cp.isCancelled()
                            && (cp.getDiscount() == null
                                    || !cp.getDiscount().getId().equals(discount.getId())));
            if (hasOtherPayment) {
                throw new IllegalStateException("Cancel later payments on penalty " + penalty.getId() + " first");
            }
        }

        Map<Long, Charge> affectedCharges = new LinkedHashMap<>();
        for (ChargePayment allocation : allocations) {
            if (allocation.isCancelled()) {
                continue;
            }
            allocation.setCancelled(true);
            chargePaymentRepository.save(allocation);
            Charge charge = allocation.getCharge();
            if (!charge.isCancelled()) {
                affectedCharges.put(charge.getId(), charge);
            }
        }
        chargePaymentRepository.flush();
        for (Charge charge : affectedCharges.values()) {
            BigDecimal activePaid = chargePaymentRepository.sumPaidAmount(charge.getId());
            boolean fullyPaid = activePaid.compareTo(charge.getAmount()) >= 0;
            charge.setPaid(fullyPaid);
            charge.setPaidDate(fullyPaid
                    ? chargePaymentRepository.findByChargeId(charge.getId()).stream()
                            .filter(cp -> !cp.isCancelled())
                            .map(ChargePayment::getPaidDate)
                            .max(Comparator.naturalOrder())
                            .orElse(null)
                    : null);
            chargeRepository.save(charge);
        }

        BigDecimal balance = ledgerUtils.calculateCustomerBalance(customer);
        LocalDateTime entryTime = LocalDateTime.now();
        if (!entryTime.isAfter(discount.getLedgerEntry().getDate())) {
            entryTime = discount.getLedgerEntry().getDate().plusNanos(1);
        }
        for (PenaltyCharge penalty : penalties) {
            if (penalty.isCancelled()) {
                continue;
            }
            penalty.setCancelled(true);
            penalty.setCancelledDate(entryTime);
            penalty.setPaid(false);
            penalty.setPaidDate(null);
            penaltyChargeRepository.save(penalty);

            balance = balance.subtract(penalty.getAmount());
            LedgerEntry penaltyReversal = new LedgerEntry();
            penaltyReversal.setCustomer(customer);
            penaltyReversal.setDate(entryTime);
            penaltyReversal.setDebit(BigDecimal.ZERO);
            penaltyReversal.setCredit(penalty.getAmount());
            penaltyReversal.setBalance(balance);
            penaltyReversal.setCharge(penalty);
            penaltyReversal.setEntryBy(cancelledBy);
            ledgerEntryRepository.save(penaltyReversal);
            entryTime = entryTime.plusNanos(1);
        }

        balance = balance.add(discount.getAmount());
        LedgerEntry reversal = new LedgerEntry();
        reversal.setCustomer(customer);
        reversal.setDate(entryTime);
        reversal.setDebit(discount.getAmount());
        reversal.setCredit(BigDecimal.ZERO);
        reversal.setBalance(balance);
        reversal.setEntryBy(cancelledBy);
        ledgerEntryRepository.save(reversal);

        discount.setCancelledAt(entryTime);
        discount.setCancelledBy(cancelledBy);
        discount.setCancellationReason(reason.trim());
        discount.setReversalLedgerEntry(reversal);
        return discountRepository.save(discount);
    }

    public List<DiscountResponseDTO> getDiscountsByCustomer(Long customerId) {
        return discountRepository
                .findByLedgerEntry_Customer_IdOrderByDateDesc(customerId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<DiscountResponseDTO> getDiscountsByDateRange(LocalDate startDate, LocalDate endDate) {
        return discountRepository
                .findByDateBetween(startDate, endDate)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private DiscountResponseDTO toDTO(Discount d) {
        LedgerEntry le = d.getLedgerEntry();
        Customer c = le.getCustomer();
        DiscountResponseDTO dto = new DiscountResponseDTO(
                d.getId(),
                c.getId(),
                c.getCustomersNameEnglish(),
                c.getCustomerNo(),
                d.getAmount(),
                d.getReason(),
                d.getDate(),
                le.getEntryBy(),
                le.getBalance());
        dto.setCancelledAt(d.getCancelledAt());
        dto.setCancelledBy(d.getCancelledBy());
        dto.setCancellationReason(d.getCancellationReason());
        return dto;
    }

    private PenaltyCharge createPenaltyCharge(
            Long customerId,
            BigDecimal penalty,
            Charge sourceCharge,
            ReceiptNumber receiptNumber) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        System.out.println(
                "Penalty charge created for customer: "
                        + customer.getCustomersNameEnglish()
                        + " with penalty: "
                        + penalty);

        PenaltyCharge penaltyCharge = new PenaltyCharge();
        penaltyCharge.setCustomer(customer);
        penaltyCharge.setAmount(penalty);
        penaltyCharge.setReceiptNumber(receiptNumber);
        penaltyCharge.setSourceCharge(sourceCharge);

        chargeRepository.save(penaltyCharge);
        ledgerUtils.addChargeToLedger(penaltyCharge, "System");

        return penaltyCharge;
    }
}

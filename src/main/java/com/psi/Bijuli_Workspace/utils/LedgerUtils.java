package com.psi.Bijuli_Workspace.utils;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.controller.CustomerController;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;

@Component
public class LedgerUtils {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private RateRepository rateRepository;

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private VatRepository vatRepository;

    public LedgerEntry buildLedgerEntry(
            Charge charge,
            BigDecimal currentBalance,
            String entryBy) {

        BigDecimal chargeAmount = charge.getAmount();
        BigDecimal debitAmount = chargeAmount;
        BigDecimal creditAmount = BigDecimal.ZERO;

        if (currentBalance.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal advancePayment = currentBalance.abs();
            BigDecimal amountPaidInternally = advancePayment.min(chargeAmount);

            if (amountPaidInternally.compareTo(BigDecimal.ZERO) > 0) {
                ChargePayment internalPayment = new ChargePayment();
                internalPayment.setCharge(charge);
                internalPayment.setAmount(amountPaidInternally);
                internalPayment.setPaidDate(LocalDateTime.now());
                charge.addPayment(internalPayment);

                creditAmount = amountPaidInternally;

                BigDecimal totalPaid = (charge.getId() == null)
                        ? BigDecimal.ZERO
                        : chargePaymentRepository.sumPaidAmount(charge.getId());

                BigDecimal newTotalPaid = totalPaid.add(amountPaidInternally);

                if (newTotalPaid.compareTo(chargeAmount) >= 0) {
                    charge.setPaid(true);
                    charge.setPaidDate(LocalDateTime.now());
                }

            }
        }

        LedgerEntry ledgerEntry = new LedgerEntry();
        ledgerEntry.setCustomer(charge.getCustomer());
        ledgerEntry.setDate(LocalDateTime.now());
        ledgerEntry.setDebit(debitAmount);
        ledgerEntry.setCredit(creditAmount);
        ledgerEntry.setBalance(
                currentBalance.compareTo(BigDecimal.ZERO) < 0
                        ? currentBalance.add(debitAmount)
                        : currentBalance.add(debitAmount).subtract(creditAmount));
        ledgerEntry.setEntryBy(entryBy);
        ledgerEntry.setCharge(charge);

        return ledgerEntry;
    }

    public void addChargeToLedger(Charge charge, String entryBy) {
        BigDecimal currentBalance = calculateCustomerBalance(charge.getCustomer());

        LedgerEntry entry = buildLedgerEntry(charge, currentBalance, entryBy);

        chargeRepository.save(charge);
        ledgerEntryRepository.save(entry);
    }

    public void addChargesToLedgerBatch(
            List<? extends Charge> charges,
            String entryBy) {

        if (charges.isEmpty())
            return;

        var chargesByCustomer = charges.stream()
                .collect(Collectors.groupingBy(Charge::getCustomer));

        List<LedgerEntry> ledgerEntries = new ArrayList<>();

        for (var entry : chargesByCustomer.entrySet()) {

            Customer customer = entry.getKey();
            BigDecimal runningBalance = calculateCustomerBalance(customer);

            for (Charge charge : entry.getValue()) {
                LedgerEntry ledgerEntry = buildLedgerEntry(charge, runningBalance, entryBy);

                runningBalance = ledgerEntry.getBalance();
                ledgerEntries.add(ledgerEntry);
            }
        }

        chargeRepository.saveAll(charges);
        ledgerEntryRepository.saveAll(ledgerEntries);
    }

    public BigDecimal calculateCustomerBalance(Customer customer) {
        BigDecimal balance = ledgerEntryRepository.findLatestBalance(customer.getId());
        return balance != null ? balance : BigDecimal.ZERO;
    }

    public BigDecimal calculateTieredAmount(
            BigDecimal consumptionUnits,
            CustomerType customerType) {

        List<Rate> rates = rateRepository.findByRateTypeAndCustomerTypeAndAmpereRatingIsNullOrderByMinThresholdAsc(
                RateType.UNIT_CONSUMPTION, customerType);

        if (rates.isEmpty()) {
            rates = rateRepository.findByRateTypeAndCustomerTypeIsNullAndAmpereRatingIsNullOrderByMinThresholdAsc(
                    RateType.UNIT_CONSUMPTION);
        }

        if (rates.isEmpty()) {
            throw new RuntimeException("No rates defined");
        }

        // Flat-rate case (no slabs)
        if (rates.size() == 1 &&
                rates.get(0).getMinThreshold() == null &&
                rates.get(0).getMaxThreshold() == null) {

            return consumptionUnits.multiply(rates.get(0).getValue());
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        int consumedUnits = consumptionUnits.intValue(); // units are discrete

        for (Rate rate : rates) {

            int min = rate.getMinThreshold() != null
                    ? rate.getMinThreshold()
                    : 1;

            Integer max = rate.getMaxThreshold();

            int start = min;
            int end = (max == null)
                    ? consumedUnits
                    : Math.min(max, consumedUnits);

            int billableUnits = Math.max(0, end - start + 1);

            if (billableUnits <= 0) {
                continue;
            }

            totalAmount = totalAmount.add(
                    rate.getValue().multiply(BigDecimal.valueOf(billableUnits)));
        }

        return totalAmount;
    }

    /*
     * ────────────────────────────────────────────────────────────────
     * POLYMORPHIC PENALTY CALCULATION - MAIN ENTRY POINT
     * ────────────────────────────────────────────────────────────────
     */

    /**
     * Calculate penalty for any charge type using polymorphism.
     * This is the main method to be called from payment processing.
     * 
     * @param charge      The charge to calculate penalty for
     * @param amountToPay The amount being paid (for calculating penalty on that
     *                    specific amount)
     * @return Penalty amount (BigDecimal.ZERO if no penalty applicable)
     */
    public BigDecimal calculatePenaltyForCharge(Charge charge, BigDecimal amountToPay) {
        // Check if penalty is applicable for this charge
        if (!charge.isPenaltyApplicable()) {
            return BigDecimal.ZERO;
        }

        // Delegate to specific penalty calculation based on charge type
        if (charge instanceof MeterReadingCharge) {
            return determinePenaltyOnAmount((MeterReadingCharge) charge, amountToPay);
        } else if (charge instanceof AdministrativeCharge) {
            return calculateAdministrativeChargePenalty((AdministrativeCharge) charge, amountToPay);
        }
        // Add more charge types here as needed
        // else if (charge instanceof SomeOtherCharge) {
        // return calculateSomeOtherChargePenalty((SomeOtherCharge) charge,
        // amountToPay);
        // }

        // Default: no penalty for unknown charge types
        return BigDecimal.ZERO;
    }

    /*
     * ────────────────────────────────────────────────────────────────
     * DETERMINING PENALTY UTILS METHODS - METER READING CHARGE
     * ────────────────────────────────────────────────────────────────
     */

    /**
     * Penalty on whatever part of the MeterReadingCharge is still unpaid.
     * 
     * @deprecated Use calculatePenaltyForCharge() for polymorphic penalty
     *             calculation
     */
    public BigDecimal determinePenalty(Charge charge) {
        if (!(charge instanceof MeterReadingCharge))
            return BigDecimal.ZERO;

        MeterReadingCharge mrc = (MeterReadingCharge) charge;
        BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());

        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO;

        return determinePenaltyOnAmount(mrc, unpaidAmount);
    }

    /**
     * Penalty on an ad-hoc "amountToPayNow" for MeterReadingCharge.
     * This uses the verified date to determine penalty rate.
     */
    public BigDecimal determinePenaltyOnAmount(MeterReadingCharge mrc, BigDecimal amountToPayNow) {
        if (amountToPayNow.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO; // paying nothing ⇒ no penalty

        amountToPayNow = penaltyBase(mrc, amountToPayNow);
        if (amountToPayNow.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO;

        long daysDuration = daysSinceVerified(mrc.getVerifiedDate());
        BigDecimal penaltyRate = findPenaltyRate(daysDuration, mrc.getCustomer());
        return calculatePenaltyAmount(amountToPayNow, penaltyRate);
    }

    /*
     * ────────────────────────────────────────────────────────────────
     * PENALTY CALCULATION FOR ADMINISTRATIVE CHARGES
     * ────────────────────────────────────────────────────────────────
     */

    /**
     * Calculate penalty for AdministrativeCharge.
     * Uses the charge creation date to determine penalty duration.
     * 
     * @param ac          The administrative charge
     * @param amountToPay The amount being paid
     * @return Penalty amount
     */
    private BigDecimal calculateAdministrativeChargePenalty(AdministrativeCharge ac, BigDecimal amountToPay) {
        if (amountToPay.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO; // paying nothing ⇒ no penalty

        long daysDuration = daysSinceVerified(ac.getCreatedDate());
        BigDecimal penaltyRate = findPenaltyRate(daysDuration, ac.getCustomer());
        return calculatePenaltyAmount(amountToPay, penaltyRate);
    }

    /**
     * Calculate penalty based ONLY on remaining unpaid amount.
     * Does not require amountToPay.
     */
    public BigDecimal calculatePenaltyOnOutstandingAmount(Charge charge) {
        if (!charge.isPenaltyApplicable()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());

        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (charge instanceof MeterReadingCharge) {
            MeterReadingCharge mrc = (MeterReadingCharge) charge;
            long daysDuration = daysSinceVerified(mrc.getVerifiedDate());
            BigDecimal penaltyRate = findPenaltyRate(daysDuration, mrc.getCustomer());
            return calculatePenaltyAmount(penaltyBase(charge, unpaidAmount), penaltyRate);

        } else if (charge instanceof AdministrativeCharge) {
            AdministrativeCharge ac = (AdministrativeCharge) charge;
            long daysDuration = daysSinceVerified(ac.getCreatedDate());
            BigDecimal penaltyRate = findPenaltyRate(daysDuration, ac.getCustomer());
            return calculatePenaltyAmount(unpaidAmount, penaltyRate);
        }

        return BigDecimal.ZERO;
    }

    /*
     * ────────────────────────────────────────────────────────────────
     * PRIVATE HELPERS FOR DETERMINING PENALTY
     * ────────────────────────────────────────────────────────────────
     */

    /** Inclusive day count (original code added +1). */
    private static long daysSinceVerified(LocalDateTime verifiedDate) {
        if (verifiedDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(verifiedDate, LocalDateTime.now()) + 1;
    }

    /**
     * Retrieves the percentage rate that matches the day range and customer.
     * Mirrors your original for-loop & fall-back sequence.
     */
    private BigDecimal findPenaltyRate(long daysDuration, Customer customer) {
        CustomerType customerType = null;
        if (customer.getCustomerType() != null) {
            customerType = customerTypeRepository
                    .findById(customer.getCustomerType().getId())
                    .orElse(null);
        }

        List<Rate> penaltyRates = rateRepository
                .findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.PENALTY, customerType);

        if (penaltyRates.isEmpty()) {
            penaltyRates = rateRepository
                    .getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);
        }

        BigDecimal penaltyRate = BigDecimal.ZERO;
        for (Rate rate : penaltyRates) {
            boolean meetsMin = rate.getMinThreshold() == null || daysDuration >= rate.getMinThreshold();
            boolean meetsMax = rate.getMaxThreshold() == null || daysDuration <= rate.getMaxThreshold();
            if (meetsMin && meetsMax) {
                penaltyRate = rate.getValue();
                break;
            }
        }
        return penaltyRate;
    }

    /** amount × (rate / 100) → rounded HALF_UP to whole units (unchanged). */
    private static BigDecimal calculatePenaltyAmount(BigDecimal base, BigDecimal percentRate) {
        return base.multiply(percentRate.divide(BigDecimal.valueOf(100)))
                .setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Returns the energy-only (VAT-exclusive) portion of a gross amount for a
     * meter reading charge. Penalty is charged on the energy amount, never on VAT.
     */
    private BigDecimal penaltyBase(Charge charge, BigDecimal grossAmount) {
        if (grossAmount == null || grossAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (!(charge instanceof MeterReadingCharge)) {
            return grossAmount;
        }

        BigDecimal chargeAmount = charge.getAmount();
        if (chargeAmount == null || chargeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return grossAmount;
        }

        BigDecimal vatAmount = vatRepository.findByChargeId(charge.getId())
                .map(Vat::getVatAmount)
                .orElse(BigDecimal.ZERO);
        if (vatAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return grossAmount;
        }

        BigDecimal energyRatio = chargeAmount.subtract(vatAmount).divide(chargeAmount, MathContext.DECIMAL128);
        return grossAmount.multiply(energyRatio);
    }
}
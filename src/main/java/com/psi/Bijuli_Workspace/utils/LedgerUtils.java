package com.psi.Bijuli_Workspace.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.controller.CustomerController;
import com.psi.Bijuli_Workspace.model.AmpereRating; // Add this import
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;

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

    public void addChargeToLedger(Charge charge, String entryBy) {
        BigDecimal currentBalance = calculateCustomerBalance(charge.getCustomer());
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
                internalPayment.setReceiptNumber(null);
                charge.addPayment(internalPayment);

                creditAmount = amountPaidInternally;

                if (charge.isFullyPaid()) {
                    charge.setPaid(true);
                    charge.setPaidDate(LocalDateTime.now());
                }

                chargeRepository.save(charge);
            }
        }

        LedgerEntry ledgerEntry = new LedgerEntry();
        ledgerEntry.setCustomer(charge.getCustomer());
        ledgerEntry.setDate(LocalDateTime.now());
        ledgerEntry.setDebit(debitAmount);
        ledgerEntry.setCredit(creditAmount);
        ledgerEntry.setBalance(currentBalance.compareTo(BigDecimal.ZERO) < 0 ? currentBalance.add(debitAmount)
                : currentBalance.add(debitAmount).subtract(creditAmount));
        ledgerEntry.setEntryBy(entryBy);
        ledgerEntry.setCharge(charge);
        ledgerEntryRepository.save(ledgerEntry);
    }

    public BigDecimal calculateCustomerBalance(Customer customer) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerIdOrderByDateDesc(customer.getId());
        return entries.isEmpty() ? BigDecimal.ZERO : entries.get(0).getBalance();
    }

    public BigDecimal calculateTieredAmount(BigDecimal consumptionUnits, CustomerType customerType) {
        List<Rate> rates;

        // Try customer-specific rate first (ignore ampereRating)
        rates = rateRepository.findByRateTypeAndCustomerTypeAndAmpereRatingIsNullOrderByMinThresholdAsc(
                RateType.UNIT_CONSUMPTION, customerType);

        // Fallback to general rate
        if (rates.isEmpty()) {
            rates = rateRepository.findByRateTypeAndCustomerTypeIsNullAndAmpereRatingIsNullOrderByMinThresholdAsc(
                    RateType.UNIT_CONSUMPTION);
        }

        if (rates.isEmpty()) {
            throw new RuntimeException("No rates defined for customerType: " + customerType + " or general fallback.");
        }

        // Flat rate case
        if (rates.size() == 1 && rates.get(0).getMinThreshold() == null && rates.get(0).getMaxThreshold() == null) {
            return consumptionUnits.multiply(rates.get(0).getValue());
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal unitsRemaining = consumptionUnits;

        for (Rate rate : rates) {
            if (unitsRemaining.compareTo(BigDecimal.ZERO) <= 0)
                break;

            BigDecimal tierUnits;
            int minThreshold = rate.getMinThreshold() != null ? rate.getMinThreshold() : 0;
            Integer maxThreshold = rate.getMaxThreshold();

            if (maxThreshold == null) {
                tierUnits = unitsRemaining;
            } else {
                BigDecimal tierMin = BigDecimal.valueOf(minThreshold);
                BigDecimal tierMax = BigDecimal.valueOf(maxThreshold);

                if (consumptionUnits.compareTo(tierMin) <= 0)
                    continue;

                tierUnits = consumptionUnits.min(tierMax).subtract(tierMin);
                if (tierUnits.compareTo(BigDecimal.ZERO) < 0) {
                    tierUnits = BigDecimal.ZERO;
                }
            }

            BigDecimal tierAmount = tierUnits.multiply(rate.getValue());
            totalAmount = totalAmount.add(tierAmount);
            unitsRemaining = unitsRemaining.subtract(tierUnits);
        }

        return totalAmount;
    }

    /*
     * ──────────────────────────────────────────────────────────────── 
     * DETERMINING PENALTY UTILS METHODS 
     * ────────────────────────────────────────────────────────────────
     */

    /**
     * Penalty on whatever part of the charge is still unpaid.
     */
    public BigDecimal determinePenalty(Charge charge) {

        if (!(charge instanceof MeterReadingCharge))
            return BigDecimal.ZERO;

        BigDecimal totalPaid = charge.getTotalPaid() != null ? charge.getTotalPaid() : BigDecimal.ZERO;
        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO; 

        long daysDuration = daysSinceVerified(((MeterReadingCharge) charge).getVerifiedDate());

        BigDecimal penaltyRate = findPenaltyRate(daysDuration, charge.getCustomer());
        return calculatePenaltyAmount(unpaidAmount, penaltyRate);
    }

    /**
     * Penalty on an ad-hoc “amountToPayNow”.
     */
    public BigDecimal determinePenaltyOnAmount(Charge charge, BigDecimal amountToPayNow) {

        if (!(charge instanceof MeterReadingCharge))
            return BigDecimal.ZERO;

        if (amountToPayNow.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO; // paying nothing ⇒ no penalty

        long daysDuration = daysSinceVerified(((MeterReadingCharge) charge).getVerifiedDate());

        BigDecimal penaltyRate = findPenaltyRate(daysDuration, charge.getCustomer());
        return calculatePenaltyAmount(amountToPayNow, penaltyRate);
    }

    /*
     * ──────────────────────────────────────────────────────────────── *
     * PRIVATE HELPERS FOR DETERMINING PENALTY *
     * ────────────────────────────────────────────────────────────────
     */

    /** Inclusive day count (original code added +1). */
    private static long daysSinceVerified(LocalDateTime verifiedDate) {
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
    private static BigDecimal calculatePenaltyAmount(BigDecimal base,
            BigDecimal percentRate) {
        return base.multiply(percentRate.divide(BigDecimal.valueOf(100)))
                .setScale(0, RoundingMode.HALF_UP);
    }

}
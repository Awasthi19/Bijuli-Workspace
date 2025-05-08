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

    public BigDecimal determinePenalty(Charge charge) {
        // If charge is not a MeterReadingCharge, no penalty applies
        if (!(charge instanceof MeterReadingCharge))
            return BigDecimal.ZERO;

        MeterReadingCharge meterCharge = (MeterReadingCharge) charge;
        LocalDateTime currentDate = LocalDateTime.now();

        // Find the last payment date or default to upload date
        LocalDateTime uploadDate = meterCharge.getVerifiedDate();

        logger.info("Upload date: " + uploadDate);
        System.out.println("Upload date: " + uploadDate);
        System.out.println("Current date: " + currentDate);

        // Calculate how many minutes late the payment is
        long minutesLate = ChronoUnit.DAYS.between(uploadDate, currentDate);

        logger.info("Minutes late: " + minutesLate);
        System.out.println("Minutes late: " + minutesLate);

        // Calculate unpaid amount
        BigDecimal totalPaid = charge.getTotalPaid() != null ? charge.getTotalPaid() : BigDecimal.ZERO;
        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

        // If nothing unpaid, no penalty
        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO;

        Customer customer = charge.getCustomer();

        // Initialize penalty rate
        BigDecimal penaltyRate = BigDecimal.ZERO;
        List<Rate> penaltyRates = null;

        // Try to get customer type
        CustomerType customerType = null;
        if (customer.getCustomerType() != null) {
            customerType = customerTypeRepository.findById(customer.getCustomerType().getId())
                    .orElse(null);
        }

        penaltyRates = rateRepository.findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.PENALTY,
                customerType);
        if (penaltyRates.isEmpty()) {
            penaltyRates = rateRepository.getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);
        }

        for (Rate rate : penaltyRates) {
            boolean meetsMinThreshold = rate.getMinThreshold() == null || minutesLate >= rate.getMinThreshold();
            boolean meetsMaxThreshold = rate.getMaxThreshold() == null || minutesLate <= rate.getMaxThreshold();

            if (meetsMinThreshold && meetsMaxThreshold) {
                penaltyRate = rate.getValue();
                break;
            }
        }

        // Calculate penalty amount (penalty rate is assumed to be a percentage)
        return unpaidAmount.multiply(penaltyRate.divide(BigDecimal.valueOf(100))).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal determinePenaltyOnAmount(Charge charge, BigDecimal amountToPayNow) {
        // If charge is not a MeterReadingCharge, no penalty applies
        if (!(charge instanceof MeterReadingCharge))
            return BigDecimal.ZERO;
    
        MeterReadingCharge meterCharge = (MeterReadingCharge) charge;
        LocalDateTime currentDate = LocalDateTime.now();
        LocalDateTime uploadDate = meterCharge.getVerifiedDate();
    
        logger.info("Upload date: " + uploadDate);
        System.out.println("Upload date: " + uploadDate);
        System.out.println("Current date: " + currentDate);
    
        // Calculate how many minutes late the payment is
        long minutesLate = ChronoUnit.DAYS.between(uploadDate, currentDate);
    
        logger.info("Minutes late: " + minutesLate);
        System.out.println("Minutes late: " + minutesLate);
    
        // If nothing to pay, no penalty
        if (amountToPayNow.compareTo(BigDecimal.ZERO) <= 0)
            return BigDecimal.ZERO;
    
        Customer customer = charge.getCustomer();
    
        // Initialize penalty rate
        BigDecimal penaltyRate = BigDecimal.ZERO;
        List<Rate> penaltyRates = null;
    
        // Try to get customer type
        CustomerType customerType = null;
        if (customer.getCustomerType() != null) {
            customerType = customerTypeRepository.findById(customer.getCustomerType().getId())
                    .orElse(null);
        }
    
        // Fetch penalty rates based on customer type
        penaltyRates = rateRepository.findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.PENALTY, customerType);
        if (penaltyRates.isEmpty()) {
            // Fallback to rates without customer type and ampere rating
            penaltyRates = rateRepository.getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);
        }
    
        // Determine applicable penalty rate
        for (Rate rate : penaltyRates) {
            boolean meetsMinThreshold = rate.getMinThreshold() == null || minutesLate >= rate.getMinThreshold();
            boolean meetsMaxThreshold = rate.getMaxThreshold() == null || minutesLate <= rate.getMaxThreshold();
    
            if (meetsMinThreshold && meetsMaxThreshold) {
                penaltyRate = rate.getValue();
                break;
            }
        }
    
        // Calculate penalty amount (penalty rate is assumed to be a percentage)
        return amountToPayNow.multiply(penaltyRate.divide(BigDecimal.valueOf(100))).setScale(0, RoundingMode.HALF_UP);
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

}
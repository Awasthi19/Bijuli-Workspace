package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.model.VatRule;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.repository.VatRuleRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class VatService {

    @Autowired
    private VatRuleRepository vatRuleRepository;

    @Autowired
    private VatRepository vatRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    public boolean isVatEnabled() {
        return branchRepository.findTopByOrderByIdAsc()
                .map(b -> Boolean.TRUE.equals(b.getVatEnabled()))
                .orElse(false);
    }

    public Vat computeVat(MeterReadingCharge charge, BigDecimal energyAmount, int consumptionUnits,
            CustomerType customerType, boolean vatEnabled) {
        if (!vatEnabled) {
            return null;
        }

        VatRule rule = resolveRule(customerType);
        if (rule == null) {
            return null;
        }

        BigDecimal taxableAmount = computeTaxableAmount(consumptionUnits, energyAmount, rule, customerType);
        if (taxableAmount == null || taxableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal vatAmount = taxableAmount.multiply(rule.getVatPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        Vat vat = new Vat();
        vat.setCharge(charge);
        vat.setVatAmount(vatAmount);
        vat.setVatPercent(rule.getVatPercent());
        vat.setTaxableAmount(taxableAmount);
        return vat;
    }

    private VatRule resolveRule(CustomerType customerType) {
        if (customerType != null) {
            List<VatRule> rules = vatRuleRepository.findByCustomerTypeAndActiveTrueOrderByMinThresholdAsc(customerType);
            if (!rules.isEmpty()) {
                return rules.get(0);
            }
        }

        List<VatRule> defaults = vatRuleRepository.findByCustomerTypeIsNullAndActiveTrueOrderByMinThresholdAsc();
        return defaults.isEmpty() ? null : defaults.get(0);
    }

    private BigDecimal computeTaxableAmount(int consumptionUnits, BigDecimal energyAmount, VatRule rule,
            CustomerType customerType) {
        Integer threshold = rule.getMinThreshold();

        if (threshold == null || threshold <= 0) {
            return energyAmount;
        }

        if (consumptionUnits <= threshold) {
            return BigDecimal.ZERO;
        }

        BigDecimal baseAmount = ledgerUtils.calculateTieredAmount(BigDecimal.valueOf(threshold), customerType);
        return energyAmount.subtract(baseAmount).max(BigDecimal.ZERO);
    }

    /**
     * VAT portion of a paid amount for a meter reading charge, at full precision.
     * Returns ZERO when the charge has no associated VAT record.
     */
    public BigDecimal vatPortionOf(Charge charge, BigDecimal paidAmount) {
        return paymentTaxBreakdownOf(charge, paidAmount).vatAmount();
    }

    /**
     * The VAT percent applied to a meter reading charge, or null when none.
     */
    public BigDecimal vatPercentOf(Charge charge) {
        if (!(charge instanceof MeterReadingCharge)) {
            return null;
        }
        return vatRepository.findByChargeId(charge.getId()).map(Vat::getVatPercent).orElse(null);
    }

    /**
     * Taxable (VAT base) portion of a paid amount for a meter reading charge, at
     * full precision. Returns ZERO when the charge has no associated VAT record.
     */
    public BigDecimal taxablePortionOf(Charge charge, BigDecimal paidAmount) {
        return paymentTaxBreakdownOf(charge, paidAmount).taxableAmount();
    }

    /**
     * Splits a payment into taxable, VAT, and VAT-exempt portions. The exempt
     * portion is the residual so the three values always equal the paid amount.
     */
    public PaymentTaxBreakdown paymentTaxBreakdownOf(Charge charge, BigDecimal paidAmount) {
        BigDecimal amount = paidAmount == null ? BigDecimal.ZERO : paidAmount;

        if (amount.compareTo(BigDecimal.ZERO) <= 0 || charge == null || !(charge instanceof MeterReadingCharge)) {
            return new PaymentTaxBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, amount, null);
        }

        BigDecimal chargeAmount = charge.getAmount();
        if (chargeAmount == null || chargeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return new PaymentTaxBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, amount, null);
        }

        Vat vat = vatRepository.findByChargeId(charge.getId()).orElse(null);
        if (vat == null || vat.getVatAmount() == null || vat.getVatAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return new PaymentTaxBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, amount, null);
        }

        BigDecimal taxableAmount = vat.getTaxableAmount() == null
                ? BigDecimal.ZERO
                : amount.multiply(vat.getTaxableAmount()).divide(chargeAmount, MathContext.DECIMAL128);
        BigDecimal vatAmount = amount.multiply(vat.getVatAmount()).divide(chargeAmount, MathContext.DECIMAL128);
        BigDecimal vatExemptAmount = amount.subtract(taxableAmount).subtract(vatAmount).max(BigDecimal.ZERO);

        return new PaymentTaxBreakdown(taxableAmount, vatAmount, vatExemptAmount, vat.getVatPercent());
    }

    public record PaymentTaxBreakdown(
            BigDecimal taxableAmount,
            BigDecimal vatAmount,
            BigDecimal vatExemptAmount,
            BigDecimal vatPercent) {
    }
}

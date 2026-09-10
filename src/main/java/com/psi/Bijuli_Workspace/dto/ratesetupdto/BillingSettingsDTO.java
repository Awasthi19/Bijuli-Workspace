package com.psi.Bijuli_Workspace.dto.ratesetupdto;

import java.util.List;

import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ZoneDTO;

public class BillingSettingsDTO {
    private List<AmpereRatingDTO> ampereRatings;
    private List<CustomerTypeDTO> customerTypes;
    private List<TransformerDTO> transformers;
    private List<ZoneDTO> zones;
    private List<SetupChargeDTO> setupCharges;
    private List<SetupSubchargeDTO> setupSubcharges;
    private List<RateDTO> consumptionRates;
    private List<RateDTO> penaltyRates;
    private List<VatRuleDTO> vatRules;

    // Getters and Setters
    public List<AmpereRatingDTO> getAmpereRatings() {
        return ampereRatings;
    }

    public void setAmpereRatings(List<AmpereRatingDTO> ampereRatings) {
        this.ampereRatings = ampereRatings;
    }

    public List<CustomerTypeDTO> getCustomerTypes() {
        return customerTypes;
    }

    public void setCustomerTypes(List<CustomerTypeDTO> customerTypes) {
        this.customerTypes = customerTypes;
    }

    public List<SetupChargeDTO> getSetupCharges() {
        return setupCharges;
    }

    public void setSetupCharges(List<SetupChargeDTO> setupCharges) {
        this.setupCharges = setupCharges;
    }

    public List<SetupSubchargeDTO> getSetupSubcharges() {
        return setupSubcharges;
    }

    public void setSetupSubcharges(List<SetupSubchargeDTO> setupSubcharges) {
        this.setupSubcharges = setupSubcharges;
    }

    public List<RateDTO> getConsumptionRates() {
        return consumptionRates;
    }

    public void setConsumptionRates(List<RateDTO> consumptionRates) {
        this.consumptionRates = consumptionRates;
    }

    public List<RateDTO> getPenaltyRates() {
        return penaltyRates;
    }

    public void setPenaltyRates(List<RateDTO> penaltyRates) {
        this.penaltyRates = penaltyRates;
    }

    public List<VatRuleDTO> getVatRules() {
        return vatRules;
    }

    public void setVatRules(List<VatRuleDTO> vatRules) {
        this.vatRules = vatRules;
    }

    public List<TransformerDTO> getTransformers() {
        return transformers;
    }
    public void setTransformers(List<TransformerDTO> transformers) {
        this.transformers = transformers;
    }

    public List<ZoneDTO> getZones() {
        return zones;
    }

    public void setZones(List<ZoneDTO> zones) {
        this.zones = zones;
    }

}

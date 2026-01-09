package com.psi.Bijuli_Workspace.dto.ratesetupdto;

import java.util.List;

import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;

public class BillingSettingsDTO {
    private List<AmpereRatingDTO> ampereRatings;
    private List<CustomerTypeDTO> customerTypes;
    private List<TransformerDTO> transformers;
    private List<SetupChargeDTO> setupCharges;
    private List<SetupSubchargeDTO> setupSubcharges;
    private List<RateDTO> consumptionRates;
    private List<RateDTO> penaltyRates;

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

    public List<TransformerDTO> getTransformers() {
        return transformers;
    }
    public void setTransformers(List<TransformerDTO> transformers) {
        this.transformers = transformers;
    }

}
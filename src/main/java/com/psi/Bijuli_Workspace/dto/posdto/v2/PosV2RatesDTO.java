package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.util.List;

import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;

public class PosV2RatesDTO {
    private List<RateDTO> unitConsumptionRates;
    private List<RateDTO> penaltyRates;

    public List<RateDTO> getUnitConsumptionRates() { return unitConsumptionRates; }
    public void setUnitConsumptionRates(List<RateDTO> unitConsumptionRates) { this.unitConsumptionRates = unitConsumptionRates; }

    public List<RateDTO> getPenaltyRates() { return penaltyRates; }
    public void setPenaltyRates(List<RateDTO> penaltyRates) { this.penaltyRates = penaltyRates; }
}

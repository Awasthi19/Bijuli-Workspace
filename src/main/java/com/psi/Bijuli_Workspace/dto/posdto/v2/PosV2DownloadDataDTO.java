package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.util.List;

import com.psi.Bijuli_Workspace.dto.PosSettingsResponse;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;

public class PosV2DownloadDataDTO {
    private String syncToken;
    private String date;
    private PosSettingsResponse settings;
    private List<RateDTO> unitConsumptionRates;
    private PosV2ReadingPeriodDTO readingPeriod;
    private List<PosV2CustomerDTO> customers;

    public String getSyncToken() { return syncToken; }
    public void setSyncToken(String syncToken) { this.syncToken = syncToken; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public PosSettingsResponse getSettings() { return settings; }
    public void setSettings(PosSettingsResponse settings) { this.settings = settings; }

    public List<RateDTO> getUnitConsumptionRates() { return unitConsumptionRates; }
    public void setUnitConsumptionRates(List<RateDTO> unitConsumptionRates) { this.unitConsumptionRates = unitConsumptionRates; }

    public PosV2ReadingPeriodDTO getReadingPeriod() { return readingPeriod; }
    public void setReadingPeriod(PosV2ReadingPeriodDTO readingPeriod) { this.readingPeriod = readingPeriod; }

    public List<PosV2CustomerDTO> getCustomers() { return customers; }
    public void setCustomers(List<PosV2CustomerDTO> customers) { this.customers = customers; }
}

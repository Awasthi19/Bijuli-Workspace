package com.psi.Bijuli_Workspace.dto.posdto;

import java.util.List;

import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;

public class posDownloadDataDTO {
    private int readingYear;
    private int readingMonth;
    private String Date;
    private List<posDownloadDataMiniDto> posDownloadDataMiniDtoList;
    private List<RateDTO> unitConsumptionRates;

    public int getReadingYear() {
        return readingYear;
    }
    public void setReadingYear(int readingYear) {
        this.readingYear = readingYear;
    }
    public int getReadingMonth() {
        return readingMonth;
    }
    public void setReadingMonth(int readingMonth) {
        this.readingMonth = readingMonth;
    }

    public String getDate() {
        return Date;
    }
    public void setDate(String date) {
        Date = date;
    }

    public List<posDownloadDataMiniDto> getPosDownloadDataMiniDtoList() {
        return posDownloadDataMiniDtoList;
    }
    public void setPosDownloadDataMiniDtoList(List<posDownloadDataMiniDto> posDownloadDataMiniDtoList) {
        this.posDownloadDataMiniDtoList = posDownloadDataMiniDtoList;
    }
    public List<RateDTO> getUnitConsumptionRates() {
        return unitConsumptionRates;
    }
    public void setUnitConsumptionRates(List<RateDTO> unitConsumptionRates) {
        this.unitConsumptionRates = unitConsumptionRates;
    }
    
}

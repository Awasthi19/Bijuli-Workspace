package com.psi.Bijuli_Workspace.dto.additional_report;

public class MeterRankingFlatDTO {

    private String customerName;
    private String customerNo;
    private String customerType;
    private String ampereRating;
    private String meterSerial;
    private Integer consumptionUnits;
    private String transformerName;

    public MeterRankingFlatDTO(
            String customerName,
            String customerNo,
            String customerType,
            String ampereRating,
            String meterSerial,
            Integer consumptionUnits,
            String transformerName
    ) {
        this.customerName = customerName;
        this.customerNo = customerNo;
        this.customerType = customerType;
        this.ampereRating = ampereRating;
        this.meterSerial = meterSerial;
        this.consumptionUnits = consumptionUnits;
        this.transformerName = transformerName;
    }

    // getters
    public String getCustomerName() {
        return customerName;
    }
    public String getCustomerNo() {
        return customerNo;
    }
    public String getCustomerType() {
        return customerType;
    }
    public String getAmpereRating() {
        return ampereRating;
    }
    public String getMeterSerial() {
        return meterSerial;
    }
    public Integer getConsumptionUnits() {
        return consumptionUnits;
    }
    public String getTransformerName() {
        return transformerName;
    }

    // setters
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
    public void setCustomerNo(String customerNo) {
        this.customerNo = customerNo;
    }
    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }
    public void setAmpereRating(String ampereRating) {
        this.ampereRating = ampereRating;
    }
    public void setMeterSerial(String meterSerial) {
        this.meterSerial = meterSerial;
    }
    public void setConsumptionUnits(Integer consumptionUnits) {
        this.consumptionUnits = consumptionUnits;
    }
    public void setTransformerName(String transformerName) {
        this.transformerName = transformerName;
    }
    
}

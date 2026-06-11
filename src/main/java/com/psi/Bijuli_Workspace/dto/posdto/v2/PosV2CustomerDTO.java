package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PosV2CustomerDTO {
    private Long customerId;
    private String customerName;
    private String customerNo;
    private String mobileNumber;
    private AmpereRatingDTO ampereRating;
    private CustomerTypeDTO customerType;
    private boolean requiresMeterReading;
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private PosV2CustomerMeterDTO meterReadingContext;
    private PosV2CustomerBalanceDTO balance;
    private List<PosV2UnpaidChargeDTO> unpaidCharges;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerNo() { return customerNo; }
    public void setCustomerNo(String customerNo) { this.customerNo = customerNo; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public AmpereRatingDTO getAmpereRating() { return ampereRating; }
    public void setAmpereRating(AmpereRatingDTO ampereRating) { this.ampereRating = ampereRating; }

    public CustomerTypeDTO getCustomerType() { return customerType; }
    public void setCustomerType(CustomerTypeDTO customerType) { this.customerType = customerType; }

    public boolean isRequiresMeterReading() { return requiresMeterReading; }
    public void setRequiresMeterReading(boolean requiresMeterReading) { this.requiresMeterReading = requiresMeterReading; }

    public PosV2CustomerMeterDTO getMeterReadingContext() { return meterReadingContext; }
    public void setMeterReadingContext(PosV2CustomerMeterDTO meterReadingContext) { this.meterReadingContext = meterReadingContext; }

    public PosV2CustomerBalanceDTO getBalance() { return balance; }
    public void setBalance(PosV2CustomerBalanceDTO balance) { this.balance = balance; }

    public List<PosV2UnpaidChargeDTO> getUnpaidCharges() { return unpaidCharges; }
    public void setUnpaidCharges(List<PosV2UnpaidChargeDTO> unpaidCharges) { this.unpaidCharges = unpaidCharges; }
}

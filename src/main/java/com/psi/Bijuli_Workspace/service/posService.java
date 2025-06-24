package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataMiniDto;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class posService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private RateRepository rateRepository;

    public posDownloadDataDTO getAllCurrentMonthUnpaidCustomer() {
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();

        // change the bsDate to String
        String bsDateString = bsDate.getBsYear() + "-" + bsDate.getBsMonth() + "-" + "25";

        posDownloadDataDTO result = new posDownloadDataDTO();
        result.setReadingYear(newYear);
        result.setReadingMonth(newMonth);
        result.setDate(bsDateString);

        // Get unit consumption rates
        List<Rate> rates = rateRepository.findByRateTypeOrderByMinThresholdAsc(
                RateType.UNIT_CONSUMPTION);

        List<RateDTO> rateDTOs = rates.stream()
                .map(rate -> {
                    RateDTO rateDTO = new RateDTO();
                    rateDTO.setId(rate.getId());
                    rateDTO.setRateType(rate.getRateType());
                    rateDTO.setValue(rate.getValue());
                    rateDTO.setMinThreshold(rate.getMinThreshold());
                    rateDTO.setMaxThreshold(rate.getMaxThreshold());
                    rateDTO.setCustomerType(
                            rate.getCustomerType() != null ? rate.getCustomerType().getId()
                                    : null);
                    return rateDTO;
                })
                .collect(Collectors.toList());

        result.setUnitConsumptionRates(rateDTOs);

        System.out.println("Reading Year: " + newYear);
        System.out.println("Reading Month: " + newMonth);
        System.out.println("Date: " + bsDateString);
        System.out.println("Unit Consumption Rates: " + rateDTOs);
        System.out.println("Customer Data: "
                + meterReadingChargeRepository.findCustomersWithoutReadingForMonth(newYear,
                        newMonth));
        System.out.println("Customer Data Size: "
                + meterReadingChargeRepository.findCustomersWithoutReadingForMonth(newYear,
                        newMonth).size());

        // Get customer IDs and previous readings in one query
        List<Object[]> customerData = meterReadingChargeRepository.findCustomersWithoutReadingForMonth(newYear,
                newMonth);

        List<posDownloadDataMiniDto> posDownloadDataMiniDtoList = new ArrayList<>();
        for (Object[] data : customerData) {
            Long customerId = ((Number) data[0]).longValue();
            int previousReading = ((Number) data[1]).intValue();

            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException(
                            "Customer not found with ID: " + customerId));

            posDownloadDataMiniDto posDownloadDataMiniDto = new posDownloadDataMiniDto();
            AmpereRating ampereRating = customer.getAmpereRating();
            CustomerType customerType = customer.getCustomerType();

            posDownloadDataMiniDto.setCustomerId(customerId);
            posDownloadDataMiniDto.setCustomerName(customer.getCustomersNameEnglish());
            posDownloadDataMiniDto.setCustomerNo(customer.getCustomerNo());
            posDownloadDataMiniDto.setMeterSerial(customer.getMeterSerial());
            posDownloadDataMiniDto
                    .setAmpereRating(new AmpereRatingDTO(ampereRating.getId(),
                            ampereRating.getAmpereRating()));
            posDownloadDataMiniDto
                    .setCustomerType(new CustomerTypeDTO(customerType.getId(),
                            customerType.getCustomerTypeName()));
            posDownloadDataMiniDto.setMobileNumber(customer.getMobileNumber());
            posDownloadDataMiniDto.setPreviousReading(previousReading);

            BigDecimal dueAmount = ledgerUtils.calculateCustomerBalance(customer);
            BigDecimal penaltyAmount = calculatePenaltyAmount(customerId);
            BigDecimal balance = dueAmount.add(penaltyAmount).setScale(0, RoundingMode.HALF_UP);
            
            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                posDownloadDataMiniDto.setDueAmount(balance);
                posDownloadDataMiniDto.setAdvanceAmount(BigDecimal.ZERO);
            } else {
                posDownloadDataMiniDto.setDueAmount(BigDecimal.ZERO);
                posDownloadDataMiniDto.setAdvanceAmount(balance.abs());
            }

            posDownloadDataMiniDtoList.add(posDownloadDataMiniDto);
        }
        result.setPosDownloadDataMiniDtoList(posDownloadDataMiniDtoList);

        return result;
    }

    private BigDecimal calculatePenaltyAmount(Long customerId) {
        BigDecimal penaltyAmount = BigDecimal.ZERO;
        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        for (Charge charge : unpaidCharges) {
            if (charge instanceof MeterReadingCharge) {
                BigDecimal penalty = ledgerUtils.determinePenalty(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    penaltyAmount = penaltyAmount.add(penalty);
                    System.out.println("Penalty amount for charge #" + charge.getId() + ": "
                            + penalty);
                }
            }
        }
        return penaltyAmount;
    }

}

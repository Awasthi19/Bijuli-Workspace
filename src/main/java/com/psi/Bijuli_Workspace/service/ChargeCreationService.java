package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.MeterInfoDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class ChargeCreationService {

    private static final Logger logger = LoggerFactory.getLogger(ChargeCreationService.class);

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Transactional
    public void createMeterReadingCharge(MeterReadingChargeDTO dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

            // Get the most recent uncancelled meter reading charge for this customer
    MeterReadingCharge lastCharge = meterReadingChargeRepository.findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
        int previousReading = lastCharge.getReading();
        int currentReading = dto.getReading();

        // get the current date in BS
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();
        // get new bs date with the newYear and newMonth and day as 25
        LocalDate vdate = BSDateConverter.convertToAD(newYear, newMonth, 25);
        LocalDateTime verifiedDate = vdate.atStartOfDay();

        System.out.println("Previous Reading: " + previousReading);
        System.out.println("Current Reading: " + currentReading);
        int consumption_units = currentReading - previousReading;
        System.out.println("Consumption Units: " + consumption_units);

        BigDecimal consumptionUnitsInBigDecimal = BigDecimal.valueOf(consumption_units);

        BigDecimal amount = ledgerUtils.calculateTieredAmount(consumptionUnitsInBigDecimal, customer.getCustomerType());

        MeterReadingCharge charge = new MeterReadingCharge();
        charge.setCustomer(customer);
        charge.setAmount(amount);
        charge.setYear(newYear);
        charge.setMonth(newMonth);
        charge.setReading(currentReading);
        charge.setConsumptionUnits(consumption_units);
        charge.setUploadDate(LocalDateTime.now());
        charge.setVerifiedDate(verifiedDate);

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge, "admins");
    }

    @Transactional
    public String createMeterReadingChargeBatch(List<MeterReadingChargeDTO> dtoList) {
        int successCount = 0;
        int failureCount = 0;
        StringBuilder errorMessages = new StringBuilder();
        
        // Get the current date in BS once for all records
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();
        // Get new BS date with the newYear and newMonth and day as 25
        LocalDate vdate = BSDateConverter.convertToAD(newYear, newMonth, 25);
        LocalDateTime verifiedDate = vdate.atStartOfDay();
        
        for (MeterReadingChargeDTO dto : dtoList) {
            try {
                Customer customer = customerRepository.findById(dto.getCustomerId())
                        .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));
                
                // Get the most recent uncancelled meter reading charge for this customer
                MeterReadingCharge lastCharge = meterReadingChargeRepository.findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
                if (lastCharge == null) {
                    errorMessages.append("No previous meter reading found for customer ID: ")
                                .append(dto.getCustomerId()).append("\n");
                    failureCount++;
                    continue;
                }
                
                int previousReading = lastCharge.getReading();
                int currentReading = dto.getReading();
                
                // Validate readings
                if (currentReading < previousReading) {
                    errorMessages.append("Invalid reading for customer ID: ")
                                .append(dto.getCustomerId())
                                .append(" (current reading is less than previous reading)\n");
                    failureCount++;
                    continue;
                }
                
                int consumption_units = currentReading - previousReading;
                
                BigDecimal consumptionUnitsInBigDecimal = BigDecimal.valueOf(consumption_units);
                BigDecimal amount = ledgerUtils.calculateTieredAmount(consumptionUnitsInBigDecimal, customer.getCustomerType());
                
                MeterReadingCharge charge = new MeterReadingCharge();
                charge.setCustomer(customer);
                charge.setAmount(amount);
                charge.setYear(newYear);
                charge.setMonth(newMonth);
                charge.setReading(currentReading);
                charge.setConsumptionUnits(consumption_units);
                charge.setUploadDate(LocalDateTime.now());
                charge.setVerifiedDate(verifiedDate);
                
                chargeRepository.save(charge);
                ledgerUtils.addChargeToLedger(charge, "admins");
                
                successCount++;
            } catch (Exception e) {
                errorMessages.append("Error processing customer ID: ")
                            .append(dto.getCustomerId())
                            .append(" - ")
                            .append(e.getMessage())
                            .append("\n");
                failureCount++;
            }
        }
        
        return String.format("Processing completed. Success: %d, Failure: %d%s", 
                            successCount, 
                            failureCount,
                            failureCount > 0 ? "\nErrors:\n" + errorMessages.toString() : "");
    }
    
    @Transactional
    public Long createAdministrativeCharge(AdministrativeChargeDTO dto, String entryBy) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        AdministrativeCharge charge = new AdministrativeCharge();
        charge.setCustomer(customer);
        charge.setDescription(dto.getDescription());
        charge.setAmount(dto.getAmount());

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge, entryBy);

        return charge.getId();
    }

    @Transactional
    public List<Long> createBatchAdministrativeCharges(Long customerId, List<AdministrativeChargeDTO> chargesDto,String entryBy) {
        // Look up the customer once
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        List<Long> createdChargeIds = new ArrayList<>();
        List<AdministrativeCharge> chargesToSave = new ArrayList<>();

        // Create all charge entities
        for (AdministrativeChargeDTO dto : chargesDto) {
            AdministrativeCharge charge = new AdministrativeCharge();
            charge.setCustomer(customer);
            charge.setDescription(dto.getDescription());
            charge.setAmount(dto.getAmount());
            chargesToSave.add(charge);
        }

        // Save all charges in one batch
        List<AdministrativeCharge> savedCharges = chargeRepository.saveAll(chargesToSave);

        // Update ledger for each charge
        for (AdministrativeCharge charge : savedCharges) {
            ledgerUtils.addChargeToLedger(charge, entryBy);
            createdChargeIds.add(charge.getId());
        }

        return createdChargeIds;
    }

    @Transactional
    public String updateMeterInfo(MeterInfoDTO meterInfoDTO) {
        validateMeterInfoDTO(meterInfoDTO);

        Customer customer = customerRepository.findByCustomerNo(meterInfoDTO.getCustomerNumber())
                .orElseThrow(() -> {
                    return new RuntimeException("Customer not found");
                });

        customer.setMeterSerial(meterInfoDTO.getNewMeterSerial());
        customer.setMeterInitialReading(BigDecimal.valueOf(meterInfoDTO.getNewMeterInitialReading()));
        customerRepository.save(customer);

        // create the meter reading charge using
        // ChargeCreationService.createMeterReadingCharge
        // prepare dto for charge creation of meter
        MeterReadingChargeDTO meterReadingChargeDTO = new MeterReadingChargeDTO();
        meterReadingChargeDTO.setCustomerId(customer.getId());
        meterReadingChargeDTO.setReading(meterInfoDTO.getPreviousMeterCurrentReading());
        createMeterReadingCharge(meterReadingChargeDTO);

        // now set new meter reading
        // get previous reading from the last charge
        MeterReadingCharge lastCharge = meterReadingChargeRepository.findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
        int prevYear = lastCharge.getYear();
        int prevMonth = lastCharge.getMonth();

        MeterReadingCharge initialCharge = new MeterReadingCharge();
        initialCharge.setCustomer(customer);
        initialCharge.setYear(prevYear);
        initialCharge.setMonth(prevMonth);
        initialCharge.setReading(meterInfoDTO.getNewMeterInitialReading());
        initialCharge.setConsumptionUnits(0);
        initialCharge.setUploadDate(LocalDateTime.now().plusSeconds(5));
        initialCharge.setVerifiedDate(null);
        initialCharge.setAmount(BigDecimal.ZERO);
        initialCharge.setPaid(true);
        initialCharge.setPaidDate(LocalDateTime.now().plusSeconds(5));

        // save
        meterReadingChargeRepository.save(initialCharge);

        return "Meter info updated successfully";
    }

    private void validateMeterInfoDTO(MeterInfoDTO meterInfoDTO) {
        if (meterInfoDTO.getCustomerNumber() == null || meterInfoDTO.getCustomerNumber().isBlank()) {
            throw new IllegalArgumentException("Customer number cannot be null or empty");
        }
        if (meterInfoDTO.getNewMeterSerial() == null || meterInfoDTO.getNewMeterSerial().isBlank()) {
            throw new IllegalArgumentException("New meter serial cannot be null or empty");
        }
        if (meterInfoDTO.getNewMeterInitialReading() < 0) {
            throw new IllegalArgumentException("New meter initial reading cannot be negative");
        }
    }
}

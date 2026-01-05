package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VerifiedMeterReadingDateRepository;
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

    @Autowired
    private VerifiedMeterReadingDateRepository verifiedMeterReadingDateRepository;

    @Transactional
    public void createMeterReadingCharge(MeterReadingChargeDTO dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        // Get the most recent uncancelled meter reading charge for this customer
        MeterReadingCharge lastCharge = meterReadingChargeRepository
                .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
        int previousReading = lastCharge.getReading();
        int currentReading = dto.getReading();

        // get the current date in BS
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();

        // Fetch verified meter reading config (example: first record)
        VerifiedMeterReadingDate config = verifiedMeterReadingDateRepository.findFirstByOrderByIdAsc();
        int finalMonth = newMonth + config.getNextMonth();
        int day = config.getDay();

        // get new bs date with the newYear and newMonth and day as 25
        LocalDate vdate = BSDateConverter.convertToAD(newYear, finalMonth, day);
        LocalDateTime verifiedDate = vdate.atStartOfDay();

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
        charge.setPenaltyApplicable(true);

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge, "admins");
    }

    @Transactional
    public String createMeterReadingChargeBatch(List<MeterReadingChargeDTO> dtoList) {

        int successCount = 0;
        int failureCount = 0;
        StringBuilder errorMessages = new StringBuilder();

        // Get BS date once
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();

        // Verified date config
        VerifiedMeterReadingDate config = verifiedMeterReadingDateRepository.findFirstByOrderByIdAsc();

        int finalMonth = newMonth + config.getNextMonth();
        if (finalMonth > 12) {
            finalMonth = finalMonth % 12;
            newYear += 1;
        }
        int day = config.getDay();

        LocalDate vdate = BSDateConverter.convertToAD(newYear, finalMonth, day);
        LocalDateTime verifiedDate = vdate.atStartOfDay();

        List<MeterReadingCharge> chargesToLedger = new ArrayList<>();

        for (MeterReadingChargeDTO dto : dtoList) {
            try {
                Customer customer = customerRepository.findById(dto.getCustomerId())
                        .orElseThrow(() -> new RuntimeException(
                                "Customer not found with ID: " + dto.getCustomerId()));

                MeterReadingCharge lastCharge = meterReadingChargeRepository
                        .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);

                if (lastCharge == null) {
                    errorMessages.append("No previous meter reading for customer ID: ")
                            .append(dto.getCustomerId()).append("\n");
                    failureCount++;
                    continue;
                }

                int previousReading = lastCharge.getReading();
                int currentReading = dto.getReading();

                if (currentReading < previousReading) {
                    errorMessages.append("Invalid reading for customer ID: ")
                            .append(dto.getCustomerId())
                            .append(" (current < previous)\n");
                    failureCount++;
                    continue;
                }

                int consumptionUnits = currentReading - previousReading;

                BigDecimal amount = ledgerUtils.calculateTieredAmount(
                        BigDecimal.valueOf(consumptionUnits),
                        customer.getCustomerType());

                MeterReadingCharge charge = new MeterReadingCharge();
                charge.setCustomer(customer);
                charge.setYear(newYear);
                charge.setMonth(newMonth);
                charge.setReading(currentReading);
                charge.setConsumptionUnits(consumptionUnits);
                charge.setAmount(amount);
                charge.setUploadDate(LocalDateTime.now());
                charge.setVerifiedDate(verifiedDate);
                charge.setPenaltyApplicable(true);

                chargesToLedger.add(charge);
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

        if (!chargesToLedger.isEmpty()) {
            ledgerUtils.addChargesToLedgerBatch(chargesToLedger, "admins");
        }

        return String.format(
                "Processing completed. Success: %d, Failure: %d%s",
                successCount,
                failureCount,
                failureCount > 0 ? "\nErrors:\n" + errorMessages : "");
    }

    @Transactional
    public Long createAdministrativeCharge(AdministrativeChargeDTO dto, String entryBy) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        AdministrativeCharge charge = new AdministrativeCharge();
        charge.setCustomer(customer);
        charge.setDescription(dto.getDescription());
        charge.setAmount(dto.getAmount());

        // Set penalty applicable if provided in DTO, default to false
        if (dto.isPenaltyApplicable() != null) {
            charge.setPenaltyApplicable(dto.isPenaltyApplicable());
        }

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge, entryBy);

        return charge.getId();
    }

    @Transactional
    public List<Long> createBatchAdministrativeCharges(
            Long customerId,
            List<AdministrativeChargeDTO> chargesDto,
            String entryBy) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        List<AdministrativeCharge> chargesToSave = new ArrayList<>();

        for (AdministrativeChargeDTO dto : chargesDto) {
            AdministrativeCharge charge = new AdministrativeCharge();
            charge.setCustomer(customer);
            charge.setDescription(dto.getDescription());
            charge.setAmount(dto.getAmount());

            if (dto.isPenaltyApplicable() != null) {
                charge.setPenaltyApplicable(dto.isPenaltyApplicable());
            }

            chargesToSave.add(charge);
        }

        // 🔹 Single ledger operation with correct running balance
        ledgerUtils.addChargesToLedgerBatch(chargesToSave, entryBy);

        List<Long> createdChargeIds = new ArrayList<>();
        for (AdministrativeCharge charge : chargesToSave) {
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
        MeterReadingCharge lastCharge = meterReadingChargeRepository
                .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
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

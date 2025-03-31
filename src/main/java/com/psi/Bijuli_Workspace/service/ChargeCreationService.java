package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class ChargeCreationService {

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

        MeterReadingCharge lastCharge = meterReadingChargeRepository.findTopByCustomerOrderByIdDesc(customer);
        BigDecimal previousReading = (lastCharge != null) ? lastCharge.getCurrentReading() : BigDecimal.ZERO;
        BigDecimal currentReading = dto.getCurrentReading();
        BigDecimal consumptionUnits = currentReading.subtract(previousReading);

        BigDecimal amount = ledgerUtils.calculateTieredAmount(consumptionUnits, customer.getCustomerType(), customer.getAmpereRating());

        MeterReadingCharge charge = new MeterReadingCharge();
        charge.setCustomer(customer);
        charge.setDescription("Meter Reading Charge for " + dto.getMonth() + " " + dto.getYear());
        charge.setAmount(amount);
        charge.setYear(dto.getYear());
        charge.setMonth(dto.getMonth());
        charge.setPreviousReading(previousReading);
        charge.setCurrentReading(currentReading);
        charge.setConsumptionUnits(consumptionUnits);
        charge.setUploadDate(LocalDateTime.now());

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge);
    }

    @Transactional
    public Long createAdministrativeCharge(AdministrativeChargeDTO dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        AdministrativeCharge charge = new AdministrativeCharge();
        charge.setCustomer(customer);
        charge.setDescription(dto.getDescription());
        charge.setAmount(dto.getAmount());

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge);

        return charge.getId();
    }

    @Transactional
    public List<Long> createBatchAdministrativeCharges(Long customerId, List<AdministrativeChargeDTO> chargesDto) {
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
            ledgerUtils.addChargeToLedger(charge);
            createdChargeIds.add(charge.getId());
        }

        return createdChargeIds;
    }
}

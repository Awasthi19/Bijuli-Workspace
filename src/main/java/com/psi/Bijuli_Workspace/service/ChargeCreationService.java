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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.MeterInfoDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingBatchItemResult;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.enums.AuditAction;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.repository.VerifiedMeterReadingDateRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;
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

    @Autowired
    private VatService vatService;

    @Autowired
    private VatRepository vatRepository;

    @Autowired
    private NumberGenerator numberGenerator;

    @Autowired
    private AuditTrailService auditTrailService;

    @Transactional
    public void createMeterReadingCharge(MeterReadingChargeDTO dto) {
        // Pessimistic lock serializes concurrent requests for the same customer
        Customer customer = customerRepository.findByIdForUpdate(dto.getCustomerId())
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

        int consumption_units = currentReading - previousReading;

        if (consumption_units == 0) {
            throw new IllegalArgumentException(
                    "No consumption: current reading equals previous reading for customer ID: " + dto.getCustomerId());
        }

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
        charge.setVerifiedDate(LocalDateTime.now());
        charge.setPenaltyApplicable(true);

        boolean vatEnabled = vatService.isVatEnabled();
        Vat vat = vatService.computeVat(charge, amount, consumption_units, customer.getCustomerType(), vatEnabled);
        if (vat != null) {
            charge.setAmount(amount.add(vat.getVatAmount()));
            charge.setInvoiceNumber(numberGenerator.generateInvoiceNumber());
        }

        chargeRepository.save(charge);
        if (vat != null) {
            vat.setCharge(charge);
            vatRepository.save(vat);
            recordInvoiceIssuance(charge);
        }
        ledgerUtils.addChargeToLedger(charge, "admins");
    }

    @Transactional
    public String createMeterReadingChargeBatch(List<MeterReadingChargeDTO> dtoList) {

        int successCount = 0;
        int failureCount = 0;
        StringBuilder errorMessages = new StringBuilder();

        boolean vatEnabled = vatService.isVatEnabled();
        List<Vat> vatsToSave = new ArrayList<>();

        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();

        VerifiedMeterReadingDate config = verifiedMeterReadingDateRepository.findFirstByOrderByIdAsc();
        int verifiedMonth = newMonth + config.getNextMonth();
        int verifiedYear = newYear;
        if (verifiedMonth > 12) {
            verifiedMonth = verifiedMonth % 12;
            verifiedYear += 1;
        }

        LocalDate vdate = BSDateConverter.convertToAD(verifiedYear, verifiedMonth, config.getDay());
        LocalDateTime verifiedDate = vdate.atStartOfDay();

        List<MeterReadingCharge> chargesToLedger = new ArrayList<>();

        for (MeterReadingChargeDTO dto : dtoList) {
            try {
                Customer customer = customerRepository.findByIdForUpdate(dto.getCustomerId())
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

                if (currentReading <= previousReading) {
                    errorMessages.append("Invalid reading for customer ID: ")
                            .append(dto.getCustomerId())
                            .append(currentReading == previousReading
                                    ? " (no consumption: reading unchanged)\n"
                                    : " (current < previous)\n");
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

                Vat vat = vatService.computeVat(charge, amount, consumptionUnits, customer.getCustomerType(), vatEnabled);
                if (vat != null) {
                    charge.setAmount(amount.add(vat.getVatAmount()));
                    charge.setInvoiceNumber(numberGenerator.generateInvoiceNumber());
                    vatsToSave.add(vat);
                }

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
            chargeRepository.saveAll(chargesToLedger);
            if (!vatsToSave.isEmpty()) {
                vatRepository.saveAll(vatsToSave);
            }
            chargesToLedger.stream().filter(c -> c.getInvoiceNumber() != null)
                    .forEach(this::recordInvoiceIssuance);
            ledgerUtils.addChargesToLedgerBatch(chargesToLedger, "admins");
        }

        return String.format(
                "Processing completed. Success: %d, Failure: %d%s",
                successCount,
                failureCount,
                failureCount > 0 ? "\nErrors:\n" + errorMessages : "");
    }

    @Transactional
    public List<MeterReadingBatchItemResult> createMeterReadingChargeBatchWithResults(
            List<MeterReadingChargeDTO> dtoList) {

        List<MeterReadingBatchItemResult> results = new ArrayList<>();

        boolean vatEnabled = vatService.isVatEnabled();
        List<Vat> vatsToSave = new ArrayList<>();

        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();

        VerifiedMeterReadingDate config = verifiedMeterReadingDateRepository.findFirstByOrderByIdAsc();
        int verifiedMonth = newMonth + config.getNextMonth();
        int verifiedYear = newYear;
        if (verifiedMonth > 12) {
            verifiedMonth = verifiedMonth % 12;
            verifiedYear += 1;
        }

        LocalDate vdate = BSDateConverter.convertToAD(verifiedYear, verifiedMonth, config.getDay());
        LocalDateTime verifiedDate = vdate.atStartOfDay();

        List<MeterReadingCharge> chargesToLedger = new ArrayList<>();

        for (MeterReadingChargeDTO dto : dtoList) {
            try {
                Customer customer = customerRepository.findByIdForUpdate(dto.getCustomerId())
                        .orElseThrow(() -> new RuntimeException(
                                "Customer not found with ID: " + dto.getCustomerId()));

                MeterReadingCharge lastCharge = meterReadingChargeRepository
                        .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);

                if (lastCharge == null) {
                    results.add(new MeterReadingBatchItemResult(dto.getCustomerId(), false,
                            "No previous meter reading found"));
                    continue;
                }

                int previousReading = lastCharge.getReading();
                int currentReading = dto.getReading();

                if (currentReading <= previousReading) {
                    results.add(new MeterReadingBatchItemResult(dto.getCustomerId(), false,
                            currentReading == previousReading
                                    ? "No consumption: reading unchanged (" + currentReading + ")"
                                    : "Invalid reading: current (" + currentReading + ") < previous (" + previousReading
                                            + ")"));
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

                Vat vat = vatService.computeVat(charge, amount, consumptionUnits, customer.getCustomerType(), vatEnabled);
                if (vat != null) {
                    charge.setAmount(amount.add(vat.getVatAmount()));
                    charge.setInvoiceNumber(numberGenerator.generateInvoiceNumber());
                    vatsToSave.add(vat);
                }

                chargesToLedger.add(charge);
                results.add(new MeterReadingBatchItemResult(dto.getCustomerId(), true, "Reading uploaded"));

            } catch (Exception e) {
                results.add(new MeterReadingBatchItemResult(dto.getCustomerId(), false, e.getMessage()));
            }
        }

        if (!chargesToLedger.isEmpty()) {
            chargeRepository.saveAll(chargesToLedger);
            if (!vatsToSave.isEmpty()) {
                vatRepository.saveAll(vatsToSave);
            }
            chargesToLedger.stream().filter(c -> c.getInvoiceNumber() != null)
                    .forEach(this::recordInvoiceIssuance);
            ledgerUtils.addChargesToLedgerBatch(chargesToLedger, "admins");
        }

        return results;
    }

    @Transactional
    public Long createAdministrativeCharge(AdministrativeChargeDTO dto, String entryBy) {
        Customer customer = customerRepository.findByIdForUpdate(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        AdministrativeCharge charge = new AdministrativeCharge();
        charge.setCustomer(customer);
        charge.setDescription(dto.getDescription());
        charge.setAmount(dto.getAmount());

        // Set penalty applicable if provided in DTO, default to false
        charge.setPenaltyApplicable(
                dto.isPenaltyApplicable() != null ? dto.isPenaltyApplicable() : false);

        chargeRepository.save(charge);
        ledgerUtils.addChargeToLedger(charge, entryBy);

        return charge.getId();
    }

    private void recordInvoiceIssuance(MeterReadingCharge charge) {
        String user = currentUser();
        var customer = charge.getCustomer();
        auditTrailService.record(AuditAction.INVOICE_ISSUED, user, charge.getInvoiceNumber(),
                charge.getAmount(), customer == null ? null : customer.getCustomersNameEnglish(),
                customer == null ? null : customer.getPanNumber(),
                customer == null ? null : customer.getCustomerNo());
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "system" : authentication.getName();
    }

    @Transactional
    public List<Long> createBatchAdministrativeCharges(
            Long customerId,
            List<AdministrativeChargeDTO> chargesDto,
            String entryBy) {

        Customer customer = customerRepository.findByIdForUpdate(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        List<AdministrativeCharge> chargesToSave = new ArrayList<>();

        for (AdministrativeChargeDTO dto : chargesDto) {
            AdministrativeCharge charge = new AdministrativeCharge();
            charge.setCustomer(customer);
            charge.setDescription(dto.getDescription());
            charge.setAmount(dto.getAmount());

            charge.setPenaltyApplicable(
                    dto.isPenaltyApplicable() != null ? dto.isPenaltyApplicable() : false);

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

        Customer customer = customerRepository.findByCustomerNoForUpdate(meterInfoDTO.getCustomerNumber())
                .orElseThrow(() -> {
                    return new RuntimeException("Customer not found");
                });

        customer.setMeterSerial(meterInfoDTO.getNewMeterSerial());
        customer.setMeterInitialReading(BigDecimal.valueOf(meterInfoDTO.getNewMeterInitialReading()));
        customerRepository.save(customer);

        MeterReadingCharge lastCharge = meterReadingChargeRepository
                .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);

        int consumptionUnits = meterInfoDTO.getPreviousMeterCurrentReading()
                - (lastCharge != null ? lastCharge.getReading() : 0);

        if (consumptionUnits > 0) {
            MeterReadingChargeDTO meterReadingChargeDTO = new MeterReadingChargeDTO();
            meterReadingChargeDTO.setCustomerId(customer.getId());
            meterReadingChargeDTO.setReading(meterInfoDTO.getPreviousMeterCurrentReading());
            createMeterReadingCharge(meterReadingChargeDTO);

            lastCharge = meterReadingChargeRepository
                    .findTopByCustomerAndCancelledFalseOrderByIdDesc(customer);
        }

        int prevYear, prevMonth;
        if (lastCharge != null) {
            prevYear = lastCharge.getYear();
            prevMonth = lastCharge.getMonth();
        } else {
            BSDate bsDate = BSDateConverter.getCurrentBSDate();
            prevYear = bsDate.getBsYear();
            prevMonth = bsDate.getBsMonth();
        }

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

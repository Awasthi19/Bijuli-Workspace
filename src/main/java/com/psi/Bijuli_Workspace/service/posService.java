package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataMiniDto;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class posService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private RateRepository rateRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerTypeRepository customerTypeRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    public posDownloadDataDTO getAllCurrentMonthUnpaidCustomer() {
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();
        String bsDateString = bsDate.getBsYear() + "-" + bsDate.getBsMonth() + "-" + bsDate.getBsDay();

        posDownloadDataDTO result = new posDownloadDataDTO();
        result.setReadingYear(newYear);
        result.setReadingMonth(newMonth);
        result.setDate(bsDateString);

        // Get unit consumption rates (single query)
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
                            rate.getCustomerType() != null ? rate.getCustomerType().getId() : null);
                    return rateDTO;
                })
                .collect(Collectors.toList());

        result.setUnitConsumptionRates(rateDTOs);

        // ============================================
        // OPTIMIZATION: Batch fetch all data upfront
        // ============================================

        // 1. Get customer IDs and previous readings
        List<Object[]> customerData = meterReadingChargeRepository
                .findCustomersWithoutReadingForMonth(newYear, newMonth);

        if (customerData.isEmpty()) {
            result.setPosDownloadDataMiniDtoList(new ArrayList<>());
            return result;
        }

        List<Long> customerIds = customerData.stream()
                .map(data -> ((Number) data[0]).longValue())
                .collect(Collectors.toList());

        // 2. Batch fetch customers with ampere rating and customer type (1 query with JOIN)
        Map<Long, Customer> customerMap = customerRepository.findAllById(customerIds)
                .stream()
                .collect(Collectors.toMap(Customer::getId, c -> c));

        // 3. Batch fetch latest ledger balances for all customers (1 query)
        Map<Long, BigDecimal> balanceMap = getLatestBalancesForCustomers(customerIds);

        // 4. Batch fetch unpaid charges for all customers (1 query)
        Map<Long, List<Charge>> unpaidChargesMap = getUnpaidChargesByCustomers(customerIds);

        // 5. Batch fetch all charge IDs for payment totals
        List<Long> allChargeIds = unpaidChargesMap.values().stream()
                .flatMap(List::stream)
                .map(Charge::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 6. Batch fetch payment totals for all charges (1 query)
        Map<Long, BigDecimal> chargePaidAmountsMap = getChargePaidAmountsBatch(allChargeIds);

        // 7. Pre-load all customer types (1 query)
        Set<Long> customerTypeIds = customerMap.values().stream()
                .map(Customer::getCustomerType)
                .filter(Objects::nonNull)
                .map(CustomerType::getId)
                .collect(Collectors.toSet());

        Map<Long, CustomerType> customerTypeMap = customerTypeRepository
                .findAllById(customerTypeIds)
                .stream()
                .collect(Collectors.toMap(CustomerType::getId, ct -> ct));

        // 8. Pre-load penalty rates (1-2 queries max)
        Map<Long, List<Rate>> penaltyRatesByCustomerType = new HashMap<>();
        for (Long typeId : customerTypeIds) {
            CustomerType ct = customerTypeMap.get(typeId);
            List<Rate> penaltyRates = rateRepository
                    .findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.PENALTY, ct);
            penaltyRatesByCustomerType.put(typeId, penaltyRates);
        }

        // Fallback general penalty rates
        List<Rate> generalPenaltyRates = rateRepository
                .getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);

        // ============================================
        // Build DTOs using cached data (no DB calls)
        // ============================================

        List<posDownloadDataMiniDto> posDownloadDataMiniDtoList = new ArrayList<>();

        for (Object[] data : customerData) {
            Long customerId = ((Number) data[0]).longValue();
            int previousReading = ((Number) data[1]).intValue();

            Customer customer = customerMap.get(customerId);
            if (customer == null)
                continue;

            posDownloadDataMiniDto dto = new posDownloadDataMiniDto();
            AmpereRating ampereRating = customer.getAmpereRating();
            CustomerType customerType = customer.getCustomerType();

            dto.setCustomerId(customerId);
            dto.setCustomerName(customer.getCustomersNameEnglish());
            dto.setCustomerNo(customer.getCustomerNo());
            dto.setMeterSerial(customer.getMeterSerial());

            if (ampereRating != null) {
                dto.setAmpereRating(new AmpereRatingDTO(
                        ampereRating.getId(),
                        ampereRating.getAmpereRating()));
            }

            if (customerType != null) {
                dto.setCustomerType(new CustomerTypeDTO(
                        customerType.getId(),
                        customerType.getCustomerTypeName()));
            }

            dto.setMobileNumber(customer.getMobileNumber());
            dto.setPreviousReading(previousReading);

            // Calculate balance and penalty using cached data
            BigDecimal dueAmount = balanceMap.getOrDefault(customerId, BigDecimal.ZERO);

            BigDecimal penaltyAmount = calculatePenaltyAmountOptimized(
                    customerId,
                    unpaidChargesMap,
                    chargePaidAmountsMap,
                    customerType,
                    penaltyRatesByCustomerType,
                    generalPenaltyRates);

            BigDecimal balance = dueAmount.add(penaltyAmount).setScale(0, RoundingMode.HALF_UP);

            if (balance.compareTo(BigDecimal.ZERO) > 0) {
                dto.setDueAmount(balance);
                dto.setAdvanceAmount(BigDecimal.ZERO);
            } else {
                dto.setDueAmount(BigDecimal.ZERO);
                dto.setAdvanceAmount(balance.abs());
            }

            posDownloadDataMiniDtoList.add(dto);
        }

        result.setPosDownloadDataMiniDtoList(posDownloadDataMiniDtoList);
        return result;
    }

    /**
     * Batch fetch latest ledger balance for multiple customers (1 query)
     */
    private Map<Long, BigDecimal> getLatestBalancesForCustomers(List<Long> customerIds) {
        if (customerIds.isEmpty()) {
            return new HashMap<>();
        }

        List<Object[]> results = ledgerEntryRepository
                .findLatestBalancesByCustomerIds(customerIds);

        return results.stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> (BigDecimal) row[1]));
    }

    /**
     * Batch fetch unpaid charges for multiple customers (1 query)
     */
    private Map<Long, List<Charge>> getUnpaidChargesByCustomers(List<Long> customerIds) {
        if (customerIds.isEmpty()) {
            return new HashMap<>();
        }

        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdInAndPaidFalseAndCancelledFalse(customerIds);

        return unpaidCharges.stream()
                .collect(Collectors.groupingBy(
                        charge -> charge.getCustomer().getId()));
    }

    /**
     * Batch fetch paid amounts for multiple charges (1 query)
     */
    private Map<Long, BigDecimal> getChargePaidAmountsBatch(List<Long> chargeIds) {
        if (chargeIds.isEmpty()) {
            return new HashMap<>();
        }

        List<Object[]> results = chargePaymentRepository.sumPaidAmountsBatch(chargeIds);

        return results.stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> (BigDecimal) row[1],
                        (existing, replacement) -> existing)); // In case of duplicates, keep first
    }

    /**
     * Calculate penalty using pre-loaded data (NO database calls)
     * Uses LedgerUtils approach for supporting both MeterReadingCharge and AdministrativeCharge
     */
    private BigDecimal calculatePenaltyAmountOptimized(
            Long customerId,
            Map<Long, List<Charge>> unpaidChargesMap,
            Map<Long, BigDecimal> chargePaidAmountsMap,
            CustomerType customerType,
            Map<Long, List<Rate>> penaltyRatesByCustomerType,
            List<Rate> generalPenaltyRates) {

        List<Charge> unpaidCharges = unpaidChargesMap.getOrDefault(customerId, new ArrayList<>());
        BigDecimal penaltyAmount = BigDecimal.ZERO;

        // Get penalty rates for this customer type
        List<Rate> penaltyRates = null;
        if (customerType != null && penaltyRatesByCustomerType.containsKey(customerType.getId())) {
            penaltyRates = penaltyRatesByCustomerType.get(customerType.getId());
        }
        if (penaltyRates == null || penaltyRates.isEmpty()) {
            penaltyRates = generalPenaltyRates;
        }

        for (Charge charge : unpaidCharges) {
            // Check if penalty is applicable
            if (!charge.isPenaltyApplicable()) {
                continue;
            }

            BigDecimal penalty = calculatePenaltyForChargeOptimized(
                    charge,
                    chargePaidAmountsMap,
                    penaltyRates);

            if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                penaltyAmount = penaltyAmount.add(penalty);
            }
        }

        return penaltyAmount;
    }

    /**
     * Calculate penalty for a single charge using pre-loaded data
     * Supports both MeterReadingCharge and AdministrativeCharge
     */
    private BigDecimal calculatePenaltyForChargeOptimized(
            Charge charge,
            Map<Long, BigDecimal> chargePaidAmountsMap,
            List<Rate> penaltyRates) {

        // Get total paid amount from cache
        BigDecimal totalPaid = chargePaidAmountsMap.getOrDefault(
                charge.getId(),
                BigDecimal.ZERO);

        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Determine the reference date based on charge type
        LocalDateTime referenceDate = null;
        if (charge instanceof MeterReadingCharge) {
            MeterReadingCharge mrc = (MeterReadingCharge) charge;
            referenceDate = mrc.getVerifiedDate();
        } else if (charge instanceof AdministrativeCharge) {
            AdministrativeCharge ac = (AdministrativeCharge) charge;
            referenceDate = ac.getCreatedDate();
        }

        if (referenceDate == null) {
            return BigDecimal.ZERO;
        }

        long daysDuration = ChronoUnit.DAYS.between(referenceDate, LocalDateTime.now()) + 1;

        // Find applicable penalty rate
        BigDecimal penaltyRate = BigDecimal.ZERO;
        for (Rate rate : penaltyRates) {
            boolean meetsMin = rate.getMinThreshold() == null
                    || daysDuration >= rate.getMinThreshold();
            boolean meetsMax = rate.getMaxThreshold() == null
                    || daysDuration <= rate.getMaxThreshold();
            if (meetsMin && meetsMax) {
                penaltyRate = rate.getValue();
                break;
            }
        }

        return unpaidAmount.multiply(penaltyRate.divide(BigDecimal.valueOf(100)))
                .setScale(0, RoundingMode.HALF_UP);
    }
}
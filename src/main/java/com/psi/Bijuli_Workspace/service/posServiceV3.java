package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.MathContext;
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
import com.psi.Bijuli_Workspace.dto.MeterReadingBatchItemResult;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2CustomerBalanceDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2CustomerMeterDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2PaymentIntentDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2PaymentResultDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2ReadingPeriodDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2ReadingResultDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncSummaryDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadRequestDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadResponseDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v3.PosV3CustomerDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v3.PosV3DownloadDataDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v3.PosV3UnpaidChargeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.AmpereRating;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerType;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.model.VatRule;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.CustomerTypeRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.repository.VatRuleRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;

@Service
public class posServiceV3 {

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
    @Autowired
    private VatRepository vatRepository;
    @Autowired
    private VatRuleRepository vatRuleRepository;
    @Autowired
    private ChargeService chargeService;
    @Autowired
    private PaymentService paymentService;
    @Autowired  
    private BranchService branchService;

    public PosV3DownloadDataDTO getDownloadSnapshot() throws Exception {
        return getDownloadSnapshotInternal(true, false, false);
    }

    /**
     * Builds the v4 download from all active customers. Unlike v3, v4 does
     * not add customers based on their positive ledger balance. It adds the
     * Nepali name and always includes meter-reading context.
     */
    public PosV3DownloadDataDTO getDownloadSnapshotV4() throws Exception {
        return getDownloadSnapshotInternal(false, true, true);
    }

    private PosV3DownloadDataDTO getDownloadSnapshotInternal(boolean includePositiveBalanceCustomers,
            boolean includeNepaliNames, boolean includeMeterContextForAllCustomers) throws Exception {
        BSDate bsDate = BSDateConverter.getCurrentBSDate();
        int newYear = bsDate.getBsYear();
        int newMonth = bsDate.getBsMonth();
        String bsDateString = bsDate.getBsYear() + "-" + bsDate.getBsMonth() + "-" + bsDate.getBsDay();

        List<Rate> unitRates = rateRepository.findByRateTypeOrderByMinThresholdAsc(RateType.UNIT_CONSUMPTION);
        List<RateDTO> unitRateDTOs = unitRates.stream().map(r -> toRateDTO(r)).collect(Collectors.toList());


        // Pool 1: customers who need a reading this month → (customerId, previousReading)
        List<Object[]> meterReadingData = meterReadingChargeRepository.findCustomersWithoutReadingForMonth(newYear, newMonth);
        Map<Long, Integer> previousReadingMap = meterReadingData.stream()
                .collect(Collectors.toMap(
                        d -> ((Number) d[0]).longValue(),
                        d -> ((Number) d[1]).intValue()));
        Set<Long> meterReadingCustomerIds = previousReadingMap.keySet();

        Set<Long> allCustomerIds = new java.util.HashSet<>();
        allCustomerIds.addAll(meterReadingCustomerIds);
        List<Customer> activeCustomers = null;
        if (includePositiveBalanceCustomers) {
            // v3 also includes customers who still owe money after their
            // reading has been completed.
            allCustomerIds.addAll(new java.util.HashSet<>(ledgerEntryRepository.findCustomerIdsWithPositiveBalance()));
        } else {
            // v4 deliberately has no positive-ledger filter: include every
            // active customer, regardless of payment state or reading state.
            activeCustomers = customerRepository.findAllActiveCustomers();
            allCustomerIds.addAll(activeCustomers.stream()
                    .map(Customer::getId)
                    .collect(Collectors.toSet()));
        }

        List<PosV3CustomerDTO> customers = new ArrayList<>();

        if (!allCustomerIds.isEmpty()) {
            List<Long> customerIdList = new ArrayList<>(allCustomerIds);

            List<Customer> customersForMap = activeCustomers != null
                    ? activeCustomers
                    : customerRepository.findAllById(customerIdList);
            Map<Long, Customer> customerMap = customersForMap.stream()
                    .collect(Collectors.toMap(Customer::getId, c -> c));

            Set<Long> completedReadingCustomerIds = new java.util.HashSet<>(allCustomerIds);
            completedReadingCustomerIds.removeAll(meterReadingCustomerIds);
            Map<Long, Integer> latestReadingMap = includeMeterContextForAllCustomers
                    && !completedReadingCustomerIds.isEmpty()
                    ? meterReadingChargeRepository.findTopByCustomerIdInAndCancelledFalseOrderByIdDesc(
                            completedReadingCustomerIds)
                            .stream()
                            .collect(Collectors.toMap(
                                    reading -> reading.getCustomer().getId(),
                                    MeterReadingCharge::getReading,
                                    (first, second) -> second))
                    : new HashMap<>();

            Map<Long, BigDecimal> balanceMap = getLatestBalancesForCustomers(customerIdList);
            Map<Long, List<Charge>> unpaidChargesMap = getUnpaidChargesByCustomers(customerIdList);

            List<Long> allChargeIds = unpaidChargesMap.values().stream()
                    .flatMap(List::stream)
                    .map(Charge::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            Map<Long, BigDecimal> chargePaidAmountsMap = getChargePaidAmountsBatch(allChargeIds);
            Map<Long, BigDecimal> vatByChargeId = getVatAmountsBatch(allChargeIds);

            Set<Long> customerTypeIds = customerMap.values().stream()
                    .map(Customer::getCustomerType)
                    .filter(Objects::nonNull)
                    .map(CustomerType::getId)
                    .collect(Collectors.toSet());
            Map<Long, CustomerType> customerTypeMap = customerTypeRepository.findAllById(customerTypeIds)
                    .stream()
                    .collect(Collectors.toMap(CustomerType::getId, ct -> ct));

            Map<Long, List<Rate>> penaltyRatesByCustomerType = new HashMap<>();
            for (Long typeId : customerTypeIds) {
                CustomerType ct = customerTypeMap.get(typeId);
                List<Rate> penaltyRates = rateRepository
                        .findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(RateType.PENALTY, ct);
                penaltyRatesByCustomerType.put(typeId, penaltyRates);
            }
            List<Rate> generalPenaltyRates = rateRepository
                    .getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);

            for (Long customerId : allCustomerIds) {
                Customer customer = customerMap.get(customerId);
                if (customer == null) continue;

                AmpereRating ampereRating = customer.getAmpereRating();
                CustomerType customerType = customer.getCustomerType();
                AmpereRatingDTO ampereRatingDTO = ampereRating != null
                        ? new AmpereRatingDTO(ampereRating.getId(), ampereRating.getAmpereRating()) : null;
                CustomerTypeDTO customerTypeDTO = customerType != null
                        ? new CustomerTypeDTO(customerType.getId(), customerType.getCustomerTypeName()) : null;

                BigDecimal ledgerBalance = balanceMap.getOrDefault(customerId, BigDecimal.ZERO);
                BigDecimal baseDue = ledgerBalance.max(BigDecimal.ZERO);
                BigDecimal penaltyAmount = calculatePenaltyAmountOptimized(customerId, unpaidChargesMap,
                        chargePaidAmountsMap, vatByChargeId, customerType, penaltyRatesByCustomerType, generalPenaltyRates);
                BigDecimal totalPayableNow = baseDue.add(penaltyAmount).setScale(0, RoundingMode.HALF_UP);
                BigDecimal advanceAmount = totalPayableNow.compareTo(BigDecimal.ZERO) > 0
                        ? BigDecimal.ZERO
                        : ledgerBalance.abs();

                boolean requiresMeterReading = meterReadingCustomerIds.contains(customerId);

                PosV3CustomerDTO dto = new PosV3CustomerDTO();
                dto.setCustomerId(customerId);
                dto.setCustomerName(customer.getCustomersNameEnglish());
                if (includeNepaliNames) {
                    dto.setCustomerNameNepali(customer.getCustomersNameNepali());
                }
                dto.setCustomerNo(customer.getCustomerNo());
                dto.setMobileNumber(customer.getMobileNumber());
                dto.setAmpereRating(ampereRatingDTO);
                dto.setCustomerType(customerTypeDTO);
                dto.setRequiresMeterReading(requiresMeterReading);

                if (requiresMeterReading || includeMeterContextForAllCustomers) {
                    PosV2CustomerMeterDTO meter = new PosV2CustomerMeterDTO();
                    meter.setSerial(customer.getMeterSerial());
                    meter.setPreviousReading(requiresMeterReading
                            ? previousReadingMap.getOrDefault(customerId,
                                    latestReadingMap.getOrDefault(customerId, 0))
                            : latestReadingMap.getOrDefault(customerId,
                                    previousReadingMap.getOrDefault(customerId, 0)));
                    dto.setMeterReadingContext(meter);
                }

                PosV2CustomerBalanceDTO balance = new PosV2CustomerBalanceDTO();
                balance.setDueAmount(baseDue.setScale(0, RoundingMode.HALF_UP));
                balance.setAdvanceAmount(advanceAmount);
                balance.setPenaltyAmount(penaltyAmount.setScale(0, RoundingMode.HALF_UP));
                balance.setTotalAmount(totalPayableNow);
                dto.setBalance(balance);
                dto.setUnpaidCharges(buildUnpaidCharges(
                        unpaidChargesMap.getOrDefault(customerId, new ArrayList<>()),
                        chargePaidAmountsMap, newYear, newMonth));

                customers.add(dto);
            }
        }

        PosV2ReadingPeriodDTO readingPeriod = new PosV2ReadingPeriodDTO();
        readingPeriod.setYear(newYear);
        readingPeriod.setMonth(newMonth);

        PosV3DownloadDataDTO result = new PosV3DownloadDataDTO();
        result.setSyncToken(LocalDateTime.now().toString());
        result.setDate(bsDateString);
        result.setSettings(branchService.getPosSettings());
        result.setUnitConsumptionRates(unitRateDTOs);
        result.setVatRules(vatRuleRepository.findByActiveTrue().stream()
                .map(this::toVatRuleDTO)
                .collect(Collectors.toList()));
        result.setReadingPeriod(readingPeriod);
        result.setCustomers(customers);
        return result;
    }

    private com.psi.Bijuli_Workspace.dto.ratesetupdto.VatRuleDTO toVatRuleDTO(VatRule r) {
        com.psi.Bijuli_Workspace.dto.ratesetupdto.VatRuleDTO dto = new com.psi.Bijuli_Workspace.dto.ratesetupdto.VatRuleDTO();
        dto.setId(r.getId());
        dto.setCustomerType(r.getCustomerType() != null ? r.getCustomerType().getId() : null);
        dto.setMinThreshold(r.getMinThreshold());
        dto.setVatPercent(r.getVatPercent());
        dto.setActive(r.isActive());
        return dto;
    }

    private RateDTO toRateDTO(Rate r) {
        RateDTO rd = new RateDTO();
        rd.setId(r.getId());
        rd.setRateType(r.getRateType());
        rd.setValue(r.getValue());
        rd.setMinThreshold(r.getMinThreshold());
        rd.setMaxThreshold(r.getMaxThreshold());
        rd.setCustomerType(r.getCustomerType() != null ? r.getCustomerType().getId() : null);
        rd.setAmpereRating(r.getAmpereRating() != null ? r.getAmpereRating().getId() : null);
        return rd;
    }

    public PosV2SyncUploadResponseDTO uploadSync(PosV2SyncUploadRequestDTO payload) {
        validateEnvelope(payload);

        List<PosV2ReadingResultDTO> readingResults = processReadings(payload.getReadings());
        List<PosV2PaymentResultDTO> paymentResults = processPayments(payload.getPayments(), payload.getSyncSessionId());

        PosV2SyncSummaryDTO summary = new PosV2SyncSummaryDTO();
        summary.setTotalReadings(readingResults.size());
        summary.setTotalPayments(paymentResults.size());
        summary.setSuccessPayments((int) paymentResults.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count());
        summary.setFailedPayments((int) paymentResults.stream().filter(r -> !"SUCCESS".equals(r.getStatus())).count());

        PosV2SyncUploadResponseDTO response = new PosV2SyncUploadResponseDTO();
        response.setSyncSessionId(payload.getSyncSessionId());
        response.setReadingResults(readingResults);
        response.setPaymentResults(paymentResults);
        response.setSummary(summary);
        return response;
    }

    private List<PosV2ReadingResultDTO> processReadings(List<MeterReadingChargeDTO> readings) {
        if (readings == null || readings.isEmpty()) {
            return new ArrayList<>();
        }
        List<MeterReadingBatchItemResult> batchResults = chargeService.createBatchMeterReadingChargesWithResults(readings);
        List<PosV2ReadingResultDTO> results = new ArrayList<>();
        for (MeterReadingBatchItemResult r : batchResults) {
            PosV2ReadingResultDTO row = new PosV2ReadingResultDTO();
            row.setCustomerId(r.getCustomerId());
            row.setStatus(r.isSuccess() ? "SUCCESS" : "FAILED");
            row.setMessage(r.getMessage());
            results.add(row);
        }
        return results;
    }

    private List<PosV2PaymentResultDTO> processPayments(List<PosV2PaymentIntentDTO> payments, String syncSessionId) {
        List<PosV2PaymentResultDTO> results = new ArrayList<>();
        if (payments == null) {
            return results;
        }
        for (PosV2PaymentIntentDTO payment : payments) {
            PosV2PaymentResultDTO row = new PosV2PaymentResultDTO();
            row.setClientPaymentId(payment.getClientPaymentId());
            try {
                validatePaymentIntent(payment);
                String path = "/api/pos/v2/upload-payments/" + syncSessionId;
                PaidBillDTO paidBill = paymentService.processPaymentIdempotent(
                        payment.getClientPaymentId(),
                        path,
                        payment.getCustomerId(),
                        payment.getAmount(),
                        payment.getPaidBy() == null || payment.getPaidBy().isBlank() ? "POS" : payment.getPaidBy(),
                        payment.getPaymentMethod() == null || payment.getPaymentMethod().isBlank() ? "CASH"
                                : payment.getPaymentMethod());
                row.setStatus("SUCCESS");
                row.setMessage("Payment processed");
                row.setPaidBill(paidBill);
                row.setServerReceiptNumber(paidBill.getReceiptNumber());
            } catch (Exception e) {
                row.setStatus("FAILED");
                row.setMessage(e.getMessage());
            }
            results.add(row);
        }
        return results;
    }

    private void validateEnvelope(PosV2SyncUploadRequestDTO payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Payload is required");
        }
        if (payload.getDeviceId() == null || payload.getDeviceId().isBlank()) {
            throw new IllegalArgumentException("deviceId is required");
        }
        if (payload.getSyncSessionId() == null || payload.getSyncSessionId().isBlank()) {
            throw new IllegalArgumentException("syncSessionId is required");
        }
    }

    private void validatePaymentIntent(PosV2PaymentIntentDTO payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment item cannot be null");
        }
        if (payment.getClientPaymentId() == null || payment.getClientPaymentId().isBlank()) {
            throw new IllegalArgumentException("clientPaymentId is required");
        }
        if (payment.getCustomerId() == null) {
            throw new IllegalArgumentException("customerId is required");
        }
        if (payment.getAmount() == null || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }
    }

    private List<PosV3UnpaidChargeDTO> buildUnpaidCharges(List<Charge> unpaidCharges,
            Map<Long, BigDecimal> chargePaidAmountsMap, int currentYear, int currentMonth) {
        List<PosV3UnpaidChargeDTO> rows = new ArrayList<>();
        for (Charge charge : unpaidCharges) {
            BigDecimal paid = chargePaidAmountsMap.getOrDefault(charge.getId(), BigDecimal.ZERO);
            BigDecimal unpaid = charge.getAmount().subtract(paid);
            if (unpaid.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            PosV3UnpaidChargeDTO row = new PosV3UnpaidChargeDTO();
            row.setChargeId(charge.getId());
            String chargeType = resolveChargeType(charge);
            row.setChargeType(chargeType);
            row.setDescription(buildChargeDescription(charge));
            row.setOutstandingAmount(unpaid);
            row.setReferenceDate(resolveReferenceDate(charge));
            row.setPeriodLabel(isCreatedInCurrentBsMonth(charge, currentYear, currentMonth)
                    ? "RECENT"
                    : "NONRECENT");
            rows.add(row);
        }
        return rows;
    }

    private boolean isCreatedInCurrentBsMonth(Charge charge, int currentYear, int currentMonth) {
        LocalDateTime chargeDate = charge.getCreatedDate();
        if (chargeDate == null) {
            return false;
        }

        try {
            BSDate chargeBsDate = BSDateConverter.convertToBS(
                    chargeDate.getYear(), chargeDate.getMonthValue(), chargeDate.getDayOfMonth());
            return chargeBsDate.getBsYear() == currentYear
                    && chargeBsDate.getBsMonth() == currentMonth;
        } catch (IllegalArgumentException e) {
            // A legacy date outside the converter's supported BS range is not recent.
            return false;
        }
    }

    private String resolveChargeType(Charge charge) {
        if (charge instanceof MeterReadingCharge) {
            return "ELECTRICITY";
        }
        if (charge instanceof PenaltyCharge) {
            return "PENALTY";
        }
        if (charge instanceof AdministrativeCharge) {
            return "ADMINISTRATIVE";
        }
        return "OTHER";
    }

    private String buildChargeDescription(Charge charge) {
        if (charge instanceof MeterReadingCharge mc) {
            return "महसुल: " + mc.getMonth() + "/" + mc.getYear()
                    + " [" + mc.getConsumptionUnits() + " units]";
        }
        if (charge instanceof AdministrativeCharge ac) {
            return "शुल्क: " + ac.getDescription();
        }
        if (charge instanceof PenaltyCharge pc) {
            Charge source = pc.getSourceCharge();
            if (source instanceof MeterReadingCharge mc) {
                return "जरिवाना: महसुल " + mc.getMonth() + "/" + mc.getYear()
                        + " [" + mc.getConsumptionUnits() + " units]";
            } else if (source instanceof AdministrativeCharge ac) {
                return "जरिवाना: शुल्क - " + ac.getDescription();
            }
            return "Penalty Charge";
        }
        return "Charge #" + charge.getId();
    }

    private String resolveReferenceDate(Charge charge) {
        LocalDateTime referenceDate = null;
        if (charge instanceof MeterReadingCharge meterReadingCharge) {
            referenceDate = meterReadingCharge.getVerifiedDate();
        } else if (charge instanceof AdministrativeCharge administrativeCharge) {
            referenceDate = administrativeCharge.getCreatedDate();
        }
        return referenceDate == null ? null : referenceDate.toString();
    }

    private Map<Long, BigDecimal> getLatestBalancesForCustomers(List<Long> customerIds) {
        if (customerIds.isEmpty()) {
            return new HashMap<>();
        }
        List<Object[]> results = ledgerEntryRepository.findLatestBalancesByCustomerIds(customerIds);
        return results.stream().collect(Collectors.toMap(
                row -> ((Number) row[0]).longValue(),
                row -> (BigDecimal) row[1]));
    }

    private Map<Long, List<Charge>> getUnpaidChargesByCustomers(List<Long> customerIds) {
        if (customerIds.isEmpty()) {
            return new HashMap<>();
        }
        List<Charge> unpaidCharges = chargeRepository.findByCustomerIdInAndPaidFalseAndCancelledFalse(customerIds);
        return unpaidCharges.stream().collect(Collectors.groupingBy(charge -> charge.getCustomer().getId()));
    }

    private Map<Long, BigDecimal> getChargePaidAmountsBatch(List<Long> chargeIds) {
        if (chargeIds.isEmpty()) {
            return new HashMap<>();
        }
        List<Object[]> results = chargePaymentRepository.sumPaidAmountsBatch(chargeIds);
        return results.stream().collect(Collectors.toMap(
                row -> ((Number) row[0]).longValue(),
                row -> (BigDecimal) row[1],
                (existing, replacement) -> existing));
    }

    private Map<Long, BigDecimal> getVatAmountsBatch(List<Long> chargeIds) {
        if (chargeIds.isEmpty()) {
            return new HashMap<>();
        }
        List<Object[]> results = vatRepository.findVatAmountsByChargeIds(chargeIds);
        return results.stream().collect(Collectors.toMap(
                row -> ((Number) row[0]).longValue(),
                row -> (BigDecimal) row[1],
                (existing, replacement) -> existing));
    }

    private BigDecimal calculatePenaltyAmountOptimized(Long customerId, Map<Long, List<Charge>> unpaidChargesMap,
            Map<Long, BigDecimal> chargePaidAmountsMap, Map<Long, BigDecimal> vatByChargeId, CustomerType customerType,
            Map<Long, List<Rate>> penaltyRatesByCustomerType, List<Rate> generalPenaltyRates) {
        List<Charge> unpaidCharges = unpaidChargesMap.getOrDefault(customerId, new ArrayList<>());
        BigDecimal penaltyAmount = BigDecimal.ZERO;
        List<Rate> penaltyRates = null;
        if (customerType != null && penaltyRatesByCustomerType.containsKey(customerType.getId())) {
            penaltyRates = penaltyRatesByCustomerType.get(customerType.getId());
        }
        if (penaltyRates == null || penaltyRates.isEmpty()) {
            penaltyRates = generalPenaltyRates;
        }
        for (Charge charge : unpaidCharges) {
            if (!charge.isPenaltyApplicable()) {
                continue;
            }
            BigDecimal penalty = calculatePenaltyForChargeOptimized(charge, chargePaidAmountsMap, vatByChargeId, penaltyRates);
            if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                penaltyAmount = penaltyAmount.add(penalty);
            }
        }
        return penaltyAmount;
    }

    private BigDecimal calculatePenaltyForChargeOptimized(Charge charge, Map<Long, BigDecimal> chargePaidAmountsMap,
            Map<Long, BigDecimal> vatByChargeId, List<Rate> penaltyRates) {
        BigDecimal totalPaid = chargePaidAmountsMap.getOrDefault(charge.getId(), BigDecimal.ZERO);
        BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);
        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (charge instanceof MeterReadingCharge) {
            BigDecimal chargeAmount = charge.getAmount();
            BigDecimal vatAmount = vatByChargeId.getOrDefault(charge.getId(), BigDecimal.ZERO);
            if (chargeAmount.compareTo(BigDecimal.ZERO) > 0 && vatAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal energyRatio = chargeAmount.subtract(vatAmount).divide(chargeAmount, MathContext.DECIMAL128);
                unpaidAmount = unpaidAmount.multiply(energyRatio);
            }
        }
        LocalDateTime referenceDate = null;
        if (charge instanceof MeterReadingCharge mrc) {
            referenceDate = mrc.getVerifiedDate();
        } else if (charge instanceof AdministrativeCharge ac) {
            referenceDate = ac.getCreatedDate();
        }
        if (referenceDate == null) {
            return BigDecimal.ZERO;
        }
        long daysDuration = ChronoUnit.DAYS.between(referenceDate, LocalDateTime.now()) + 1;
        BigDecimal penaltyRate = BigDecimal.ZERO;
        for (Rate rate : penaltyRates) {
            boolean meetsMin = rate.getMinThreshold() == null || daysDuration >= rate.getMinThreshold();
            boolean meetsMax = rate.getMaxThreshold() == null || daysDuration <= rate.getMaxThreshold();
            if (meetsMin && meetsMax) {
                penaltyRate = rate.getValue();
                break;
            }
        }
        return unpaidAmount.multiply(penaltyRate.divide(BigDecimal.valueOf(100))).setScale(0, RoundingMode.HALF_UP);
    }
}

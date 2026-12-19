package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.HashMap;
import java.util.Objects;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.reportdto.BalanceSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledChargeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledReceiptDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentMethodReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentRawDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CustomerDueDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyChargeReport;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyChargeReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportRow;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportRowDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportSummaryDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReceiptDetailDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.LedgerReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MeterReadingDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MeterReadingReportProjection;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyChargeReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyRange;
import com.psi.Bijuli_Workspace.dto.reportdto.PaymentMethodEntry;
import com.psi.Bijuli_Workspace.dto.reportdto.ReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.UnitConsumptionData;
import com.psi.Bijuli_Workspace.dto.reportdto.VatIssuedInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.VatIssuedReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.VatIssuedSummaryDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.VatRuleBreakdownDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.YearlyReportDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.Rate;
import com.psi.Bijuli_Workspace.model.RateType;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.ChargeReportRepository;
import com.psi.Bijuli_Workspace.repository.DiscountRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.PaymentMethodRepository;
import com.psi.Bijuli_Workspace.repository.RateRepository;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.ChargeDescriptionFormatter;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
@Transactional(readOnly = true)
public class ReportService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    @Autowired
    private ChargeReportRepository chargeReportRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private DiscountRepository discountRepository;

    @Autowired
    private VatRepository vatRepository;

    @Autowired
    private RateRepository rateRepository;

    private static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public Page<MeterReadingDTO> getMeterReadingDetails(Long customerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MeterReadingReportProjection> readings = meterReadingChargeRepository.getMeterReadingsForCustomer(customerId,
                pageable);
        return readings.map(this::convertToMeterReadingDTO);
    }

    public List<MeterReadingDTO> getMeterReadingDetailsByYear(Long customerId, int year) {
        List<MeterReadingCharge> readings = meterReadingChargeRepository.getMeterReadingOfTheYear(customerId, year);
        return convertToMeterReadingDTOList(readings);
    }

    public List<LedgerReportDTO> getLedgerDetailsByYear(Long customerId, int year) {
        List<LedgerEntry> ledgerEntries = ledgerEntryRepository.getLedgerEntriesOfTheYear(customerId, year);
        return convertToLedgerReportDTOList(ledgerEntries);
    }

    /**
     * Converts a single MeterReadingCharge to MeterReadingDTO
     */
    private MeterReadingDTO convertToMeterReadingDTO(MeterReadingCharge reading) {
        MeterReadingDTO dto = new MeterReadingDTO();

        // Set basic reading information
        dto.setChargeId(reading.getId());
        dto.setYear(reading.getYear());
        dto.setMonth(reading.getMonth());
        dto.setCurrentReading(reading.getReading());
        // Previous reading = next item in list
        if (reading.getConsumptionUnits() > 0) {
            dto.setPreviousReading(
                    reading.getReading() - reading.getConsumptionUnits());
        } else {
            dto.setPreviousReading(0);
        }
        dto.setConsumptionUnits(reading.getConsumptionUnits());

        // Format dates
        if (reading.getUploadDate() != null) {
            dto.setUploadDate(reading.getUploadDate().toString());
        }

        if (reading.getVerifiedDate() != null) {
            dto.setVerifiedDate(reading.getVerifiedDate().toString());
        }

        // Set charges
        dto.setCharges(reading.getAmount().toString());
        dto.setInvoiceNumber(reading.getInvoiceNumber());
        applyVat(dto, reading);

        // Process payments
        processMeterReadingPayments(dto, reading);

        return dto;
    }

    /**
     * Converts the lightweight paginated report projection without loading
     * CBMS/synchronization columns from MeterReadingCharge.
     */
    private MeterReadingDTO convertToMeterReadingDTO(MeterReadingReportProjection reading) {
        MeterReadingDTO dto = new MeterReadingDTO();

        dto.setChargeId(reading.getId());
        dto.setYear(reading.getYear());
        dto.setMonth(reading.getMonth());
        dto.setCurrentReading(reading.getReading());
        dto.setPreviousReading(reading.getConsumptionUnits() > 0
                ? reading.getReading() - reading.getConsumptionUnits()
                : 0);
        dto.setConsumptionUnits(reading.getConsumptionUnits());

        if (reading.getUploadDate() != null) {
            dto.setUploadDate(reading.getUploadDate().toString());
        }
        if (reading.getVerifiedDate() != null) {
            dto.setVerifiedDate(reading.getVerifiedDate().toString());
        }

        dto.setCharges(reading.getAmount().toString());
        dto.setInvoiceNumber(reading.getInvoiceNumber());
        applyVat(dto, reading.getId());
        processMeterReadingPayments(dto, reading.getId());

        return dto;
    }

    private List<MeterReadingDTO> convertToMeterReadingDTOList(List<MeterReadingCharge> readings) {
        List<MeterReadingDTO> dtoList = new ArrayList<>();

        // Assumes readings are sorted by date DESC (newest first)
        for (int i = 0; i < readings.size(); i++) {
            MeterReadingCharge reading = readings.get(i);
            MeterReadingDTO dto = new MeterReadingDTO();

            // Basic reading info
            dto.setChargeId(reading.getId());
            dto.setYear(reading.getYear());
            dto.setMonth(reading.getMonth());
            dto.setCurrentReading(reading.getReading());

            // Previous reading = next item in list
            if (reading.getConsumptionUnits() > 0) {
                dto.setPreviousReading(
                        reading.getReading() - reading.getConsumptionUnits());
            } else {
                dto.setPreviousReading(0);
            }

            // Consumption units
            dto.setConsumptionUnits(reading.getConsumptionUnits());

            // Dates
            if (reading.getUploadDate() != null) {
                dto.setUploadDate(reading.getUploadDate().toString());
            }
            if (reading.getVerifiedDate() != null) {
                dto.setVerifiedDate(reading.getVerifiedDate().toString());
            }

            // Charges
            dto.setCharges(reading.getAmount().toString());
            dto.setInvoiceNumber(reading.getInvoiceNumber());
            applyVat(dto, reading);

            // Payments
            processMeterReadingPayments(dto, reading);

            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * Process payments for a meter reading and updates the DTO
     */
    private void processMeterReadingPayments(MeterReadingDTO dto, MeterReadingCharge reading) {
        processMeterReadingPayments(dto, reading.getId());
    }

    private void processMeterReadingPayments(MeterReadingDTO dto, Long chargeId) {
        List<ChargePayment> payments = chargePaymentRepository.findByChargeId(chargeId);
        List<String> receiptNumbers = new ArrayList<>();
        BigDecimal paidAmount = BigDecimal.ZERO;

        if (payments != null && !payments.isEmpty()) {
            for (ChargePayment payment : payments) {
                if (payment.getReceiptNumber() != null) {
                    receiptNumbers.add(payment.getReceiptNumber().getName());
                }
                paidAmount = paidAmount.add(payment.getAmount());
            }
        }

        dto.setReceiptNumbers(receiptNumbers);
        dto.setPaid(paidAmount.toString());
    }

    private Vat vatFor(Charge charge) {
        if (!(charge instanceof MeterReadingCharge)) {
            return null;
        }
        return vatRepository.findByChargeId(charge.getId()).orElse(null);
    }

    private void applyVat(MeterReadingDTO dto, Long chargeId) {
        Vat vat = vatRepository.findByChargeId(chargeId).orElse(null);
        if (vat == null) {
            return;
        }
        dto.setTaxableAmount(fmt(vat.getTaxableAmount()));
        dto.setVatPercent(fmt(vat.getVatPercent()));
        dto.setVatAmount(fmt(vat.getVatAmount()));
    }

    private String fmt(BigDecimal v) {
        return v == null ? null : v.setScale(2, RoundingMode.HALF_UP).toString();
    }

    private void applyVat(MeterReadingDTO dto, Charge charge) {
        Vat vat = vatFor(charge);
        if (vat == null) {
            return;
        }
        dto.setTaxableAmount(fmt(vat.getTaxableAmount()));
        dto.setVatPercent(fmt(vat.getVatPercent()));
        dto.setVatAmount(fmt(vat.getVatAmount()));
    }

    private void applyVat(LedgerReportDTO dto, Charge charge) {
        if (charge instanceof MeterReadingCharge mrc) {
            dto.setInvoiceNumber(mrc.getInvoiceNumber());
        }
        Vat vat = vatFor(charge);
        if (vat == null) {
            return;
        }
        dto.setTaxableAmount(fmt(vat.getTaxableAmount()));
        dto.setVatPercent(fmt(vat.getVatPercent()));
        dto.setVatAmount(fmt(vat.getVatAmount()));
    }

    public Page<LedgerReportDTO> getLedgerDetails(Long customerId, Pageable pageable) {
        Page<LedgerEntry> ledgerEntries = ledgerEntryRepository.findByCustomerId(customerId, pageable);

        return ledgerEntries.map(this::convertToLedgerReportDTO);
    }

    public Page<LedgerReportDTO> getLedgerDetails(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {
        Page<LedgerEntry> ledgerEntries;

        if (startDate != null && endDate != null) {
            LocalDateTime start = startDate.atStartOfDay();
            LocalDateTime end = endDate.atTime(23, 59, 59, 999_999_999);
            ledgerEntries = ledgerEntryRepository.findByCustomerIdAndDateBetween(customerId, start, end, pageable);
        } else if (startDate != null) {
            ledgerEntries = ledgerEntryRepository.findByCustomerIdAndDateGreaterThanEqual(
                    customerId,
                    startDate.atStartOfDay(),
                    pageable);
        } else if (endDate != null) {
            ledgerEntries = ledgerEntryRepository.findByCustomerIdAndDateLessThanEqual(
                    customerId,
                    endDate.atTime(23, 59, 59, 999_999_999),
                    pageable);
        } else {
            ledgerEntries = ledgerEntryRepository.findByCustomerId(customerId, pageable);
        }

        return ledgerEntries.map(this::convertToLedgerReportDTO);
    }

    /**
     * Converts a single LedgerEntry object to LedgerReportDTO
     */
    private LedgerReportDTO convertToLedgerReportDTO(LedgerEntry entry) {
        LedgerReportDTO dto = new LedgerReportDTO();

        // Set date
        if (entry.getDate() != null) {
            dto.setDate(entry.getDate().toString());
        }

        // Set entry by
        dto.setEntryBy(entry.getEntryBy());

        // Set financial values
        dto.setDebit(entry.getDebit().toString());
        dto.setCredit(entry.getCredit().toString());
        dto.setBalance(entry.getBalance().toString());

        // Determine the type of ledger entry and set cancellation information
        if (entry.getCharge() != null) {
            // This is a charge entry
            dto.setChargeId(entry.getCharge().getId());
            dto.setIsCancelled(entry.getCharge().isCancelled());
            dto.setCancellationDate(entry.getCharge().getCancelledDate());
            applyVat(dto, entry.getCharge());
        } else if (entry.getReceiptNumber() != null) {
            // This is a payment entry
            dto.setReceiptId(entry.getReceiptNumber().getId());
            dto.setIsCancelled(entry.getReceiptNumber().isCancelled());
            dto.setCancellationDate(entry.getReceiptNumber().getCancelledDate());
        } else {
            // This is a discount entry - find the corresponding discount
            Discount discount = discountRepository.findByLedgerEntryId(entry.getId());
            if (discount == null) {
                discount = discountRepository.findByReversalLedgerEntryId(entry.getId());
            }
            if (discount != null) {
                dto.setDiscountId(discount.getId());
                dto.setDiscountReason(discount.getReason());
                dto.setIsCancelled(discount.getCancelledAt() != null);
                dto.setCancellationDate(discount.getCancelledAt());
            }
        }

        // Generate remarks
        dto.setRemarks(generateLedgerRemarks(entry));

        return dto;
    }

    /**
     * Converts a list of LedgerEntry objects to LedgerReportDTO objects
     */
    private List<LedgerReportDTO> convertToLedgerReportDTOList(List<LedgerEntry> entries) {
        List<LedgerReportDTO> dtoList = new ArrayList<>();

        for (LedgerEntry entry : entries) {
            LedgerReportDTO dto = new LedgerReportDTO();

            // Set date
            if (entry.getDate() != null) {
                dto.setDate(entry.getDate().toString());
            }

            // Set entry by
            dto.setEntryBy(entry.getEntryBy());

            // Set financial values
            dto.setDebit(entry.getDebit().toString());
            dto.setCredit(entry.getCredit().toString());
            dto.setBalance(entry.getBalance().toString());

            // Determine the type of ledger entry and set cancellation information
            if (entry.getCharge() != null) {
                // This is a charge entry
                dto.setChargeId(entry.getCharge().getId());
                dto.setIsCancelled(entry.getCharge().isCancelled());
                dto.setCancellationDate(entry.getCharge().getCancelledDate());
                applyVat(dto, entry.getCharge());
            } else if (entry.getReceiptNumber() != null) {
                // This is a payment entry
                dto.setReceiptId(entry.getReceiptNumber().getId());
                dto.setIsCancelled(entry.getReceiptNumber().isCancelled());
                dto.setCancellationDate(entry.getReceiptNumber().getCancelledDate());
            } else {
                // This is a discount entry - find the corresponding discount
                Discount discount = discountRepository.findByLedgerEntryId(entry.getId());
                if (discount == null) {
                    discount = discountRepository.findByReversalLedgerEntryId(entry.getId());
                }
                if (discount != null) {
                    dto.setDiscountId(discount.getId());
                    dto.setDiscountReason(discount.getReason());
                    dto.setIsCancelled(discount.getCancelledAt() != null);
                    dto.setCancellationDate(discount.getCancelledAt());
                }
            }

            // Generate remarks
            dto.setRemarks(generateLedgerRemarks(entry));

            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * Generates remarks for a ledger entry based on the type of entry
     */
    private String generateLedgerRemarks(LedgerEntry entry) {
        StringBuilder remarks = new StringBuilder();
        BigDecimal credit = entry.getCredit() == null ? BigDecimal.ZERO : entry.getCredit();
        BigDecimal debit = entry.getDebit() == null ? BigDecimal.ZERO : entry.getDebit();

        // Process charge-related entries
        if (entry.getCharge() != null) {
            boolean isChargeReversal = debit.compareTo(BigDecimal.ZERO) == 0
                    && credit.compareTo(BigDecimal.ZERO) > 0
                    && entry.getCharge().isCancelled();

            if (isChargeReversal) {
                remarks.append("रद्द गरिएको - ");
                remarks.append(getChargeRemarks(entry.getCharge()));
                LocalDate originalDate = ledgerEntryRepository
                        .findFirstByChargeAndDebitGreaterThanOrderByDateAscIdAsc(entry.getCharge(), BigDecimal.ZERO)
                        .map(LedgerEntry::getDate)
                        .map(dateTime -> dateTime.toLocalDate())
                        .orElse(null);

                if (originalDate != null) {
                    remarks.append(" | मूल मिति: ").append(formatBsDate(originalDate));
                }
            } else {
                remarks.append(getChargeRemarks(entry.getCharge()));
                if (entry.getCharge().isCancelled()) {
                    remarks.append(" (रद्द गरिएको)");
                }
            }
        }
        // Process payment-related entries
        else if (entry.getReceiptNumber() != null) {
            // Cancelled receipt → debit entry
            if (debit.compareTo(BigDecimal.ZERO) > 0) {
                remarks.append("भुक्तानी फिर्ता: ");
                remarks.append(entry.getReceiptNumber().getName());

                LocalDate originalDate = ledgerEntryRepository
                        .findFirstByReceiptNumberAndCreditGreaterThanOrderByDateAscIdAsc(entry.getReceiptNumber(),
                                BigDecimal.ZERO)
                        .map(LedgerEntry::getDate)
                        .map(dateTime -> dateTime.toLocalDate())
                        .orElse(null);

                if (originalDate != null) {
                    remarks.append(" | मूल मिति: ").append(formatBsDate(originalDate));
                }
            }
            // Normal payment → credit entry
            else if (credit.compareTo(BigDecimal.ZERO) > 0) {
                remarks.append("भुक्तानी: ");
                remarks.append(entry.getReceiptNumber().getName());
                if (entry.getReceiptNumber().isCancelled()) {
                    remarks.append(" (रद्द गरिएको)");
                }
            } else {
                remarks.append("भुक्तानी: "); // fallback safety
                remarks.append(entry.getReceiptNumber().getName());
            }
        }

        // Process discount entries
        else {
            Discount discount = discountRepository.findByLedgerEntryId(entry.getId());
            if (discount != null) {
                remarks.append("छुट: ").append(discount.getReason());
                if (discount.getCancelledAt() != null) {
                    remarks.append(" (रद्द गरिएको)");
                }
            } else {
                discount = discountRepository.findByReversalLedgerEntryId(entry.getId());
                if (discount != null) {
                    remarks.append("छुट फिर्ता #").append(discount.getId());
                    remarks.append(": ").append(discount.getCancellationReason());
                } else {
                    remarks.append("अज्ञात कारोबार प्रकार");
                }
            }
        }

        return remarks.toString();
    }

    private String formatBsDate(LocalDate adDate) {
        BSDate bsDate = BSDateConverter.convertToBS(adDate.getYear(), adDate.getMonthValue(), adDate.getDayOfMonth());
        return String.format("%04d-%02d-%02d", bsDate.getBsYear(), bsDate.getBsMonth(), bsDate.getBsDay());
    }

    private String getChargeRemarks(Charge charge) {
        return ChargeDescriptionFormatter.format(charge);
    }

    private List<CollectorPaymentMethodReportDTO> buildCollectorReport(
            List<CollectorPaymentRawDTO> rawRows) {

        // Build prefix -> name map from DB (single query)
        Map<String, String> prefixToName = paymentMethodRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        pm -> String.valueOf(pm.getPrefix()), // ensure String key
                        pm -> String.valueOf(pm.getName()) // ensure String value
                ));

        // Group raw rows by collector
        Map<String, List<CollectorPaymentRawDTO>> byCollector = rawRows.stream()
                .collect(Collectors.groupingBy(CollectorPaymentRawDTO::getCollector));

        return byCollector.entrySet().stream()
                .map(entry -> {
                    CollectorPaymentMethodReportDTO dto = new CollectorPaymentMethodReportDTO();
                    dto.setCollector(entry.getKey());

                    List<PaymentMethodEntry> methods = entry.getValue().stream()
                            .map(row -> {
                                PaymentMethodEntry pm = new PaymentMethodEntry();
                                pm.setPrefix(row.getPaymentPrefix());
                                pm.setMethodName(prefixToName.getOrDefault(
                                        row.getPaymentPrefix(), row.getPaymentPrefix()));
                                pm.setAmount(row.getAmount());
                                pm.setMinReceipt(row.getMinReceipt());
                                pm.setMaxReceipt(row.getMaxReceipt());
                                return pm;
                            })
                            .collect(Collectors.toList());

                    dto.setPaymentMethods(methods);
                    dto.setTotalAmount(methods.stream()
                            .map(PaymentMethodEntry::getAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));

                    return dto;
                })
                .sorted(Comparator.comparing(CollectorPaymentMethodReportDTO::getCollector))
                .collect(Collectors.toList());
    }

    public ReportDTO getGeneralReport(LocalDate startDate, LocalDate endDate) {

        List<DailyChargeReport> dailyChargeReport = chargeReportRepository
                .getDailySummaryWithAdvancePayments(startDate, endDate);

        List<DailyChargeReportDTO> dailyChargeReportDTOs = dailyChargeReport.stream()
                .map(report -> {
                    LocalDate adDate = report.getTransaction_date();
                    BSDate bsDate = BSDateConverter.convertToBS(
                            adDate.getYear(),
                            adDate.getMonthValue(),
                            adDate.getDayOfMonth());
                    String formattedBSDate = String.format("%d/%02d/%02d",
                            bsDate.getBsYear(),
                            bsDate.getBsMonth(),
                            bsDate.getBsDay());

                    DailyChargeReportDTO dto = new DailyChargeReportDTO();
                    dto.setTransaction_date(formattedBSDate);
                    dto.setTariff(report.getTariff());
                    dto.setVat_collected(report.getVat_collected());
                    dto.setAdministrative_charge(report.getAdministrative_charge());
                    dto.setPenalty_charge(report.getPenalty_charge());
                    dto.setTotal_charges(report.getTotal_charges());
                    dto.setPrev_advance_payment(report.getPrev_advance_payment());
                    dto.setTotal_charges_with_prev_advance(report.getTotal_charges_with_prev_advance());
                    dto.setTotal_credits(report.getTotal_credits());

                    return dto;
                })
                .collect(Collectors.toList());

        List<CollectorPaymentRawDTO> rawRows = chargeReportRepository
                .getCollectorPaymentMethodRaw(startDate, endDate);
        List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport = buildCollectorReport(rawRows);
        List<IndividualAdminChargesDTO> individualAdministrativeCharges = chargeReportRepository
                .findIndividualAdministrativeCharges(startDate, endDate);

        // get the discount for the date range
        BigDecimal discountAmount = chargeReportRepository.getDiscountSumAmountByDateBetween(startDate, endDate);

        ReportDTO reportDTO = new ReportDTO(dailyChargeReportDTOs, collectorPaymentMethodReport,
                individualAdministrativeCharges, discountAmount);
        reportDTO.setCancelledReceipts(chargeReportRepository.findCancelledReceipts(startDate, endDate));
        return reportDTO;
    }

    public ChargedReportDTO getChargedReport(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate cannot be before startDate");
        }

        List<ChargedReportRowDTO> rows = chargeReportRepository
                .getChargedReport(startDate, endDate.plusDays(1))
                .stream()
                .map(this::toChargedReportRow)
                .collect(Collectors.toList());

        ChargedReportSummaryDTO summary = new ChargedReportSummaryDTO();
        for (ChargedReportRowDTO row : rows) {
            summary.setPreviousDue(summary.getPreviousDue().add(row.getPreviousDue()));
            summary.setTariffCharged(summary.getTariffCharged().add(row.getTariffCharged()));
            summary.setPenaltyCharged(summary.getPenaltyCharged().add(row.getPenaltyCharged()));
            summary.setAdministrativeCharges(summary.getAdministrativeCharges().add(row.getAdministrativeCharges()));
            summary.setTotalReceivable(summary.getTotalReceivable().add(row.getTotalReceivable()));
            summary.setCollected(summary.getCollected().add(row.getCollected()));
            summary.setClosingDue(summary.getClosingDue().add(row.getClosingDue()));
        }

        List<CollectorPaymentRawDTO> rawRows = chargeReportRepository
                .getCollectorPaymentMethodRawWithReversals(startDate, endDate);
        List<CollectorPaymentMethodReportDTO> collectionBreakdown = buildCollectorReport(rawRows);
        List<IndividualAdminChargesDTO> administrativeChargesBreakdown = chargeReportRepository
                .findBilledAdministrativeCharges(startDate, endDate.plusDays(1));

        ChargedReportDTO report = new ChargedReportDTO();
        report.setRows(rows);
        report.setSummary(summary);
        report.setCollectionBreakdown(collectionBreakdown);
        report.setAdministrativeChargesBreakdown(administrativeChargesBreakdown);
        return report;
    }

    private ChargedReportRowDTO toChargedReportRow(ChargedReportRow row) {
        ChargedReportRowDTO dto = new ChargedReportRowDTO();
        dto.setCustomerId(row.getCustomerId());
        dto.setCustomerNumber(row.getCustomerNumber());
        dto.setCustomerName(row.getCustomerName());
        dto.setReceiptNo(row.getReceiptNo());
        dto.setConsumptionUnits(row.getConsumptionUnits());
        dto.setPreviousDue(safeMoney(row.getPreviousDue()));
        dto.setTariffCharged(safeMoney(row.getTariffCharged()));
        dto.setPenaltyCharged(safeMoney(row.getPenaltyCharged()));
        dto.setAdministrativeCharges(safeMoney(row.getAdministrativeCharges()));
        dto.setTotalReceivable(safeMoney(row.getTotalReceivable()));
        dto.setCollected(safeMoney(row.getCollected()));
        dto.setClosingDue(safeMoney(row.getClosingDue()));
        return dto;
    }

    private BigDecimal safeMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public List<DailyReceiptDetailDTO> getDailyReport(LocalDate date) {
        List<DailyReceiptDetailDTO> report = chargeReportRepository.getDailyReceiptDetails(date);
        return report;
    }

    public YearlyReportDTO getYearlySummaries(List<MonthlyRange> monthRanges) {
        // Determine the full year range (Asadh to next year's Shrawan)
        LocalDate yearStartDate = monthRanges.stream()
                .map(range -> LocalDate.parse(range.getStartDate(), ISO_DATE_FORMATTER))
                .min(LocalDate::compareTo)
                .orElseThrow(() -> new IllegalArgumentException("No start date found in month ranges"));

        LocalDate yearEndDate = monthRanges.stream()
                .map(range -> LocalDate.parse(range.getEndDate(), ISO_DATE_FORMATTER))
                .max(LocalDate::compareTo)
                .orElseThrow(() -> new IllegalArgumentException("No end date found in month ranges"));

        // Fetch all necessary data for the year in one go
        List<DailyChargeReport> dailyChargeReport = chargeReportRepository
                .getDailySummaryWithAdvancePayments(yearStartDate, yearEndDate);
        List<CollectorPaymentRawDTO> rawRows = chargeReportRepository
                .getCollectorPaymentMethodRaw(yearStartDate, yearEndDate);
        List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport = buildCollectorReport(rawRows);
        List<CancelledChargeDTO> cancelledCharges = chargeReportRepository
                .findChargesInDateRange(yearStartDate, yearEndDate);
        List<CancelledReceiptDTO> cancelledReceipts = chargeReportRepository
                .findCancelledReceipts(yearStartDate, yearEndDate);
        List<IndividualAdminChargesDTO> individualAdministrativeCharges = chargeReportRepository
                .findIndividualAdministrativeCharges(yearStartDate, yearEndDate);
        BigDecimal discountAmount = chargeReportRepository
                .getDiscountSumAmountByDateBetween(yearStartDate, yearEndDate);

        List<MonthlyChargeReportDTO> result = new ArrayList<>();

        for (MonthlyRange range : monthRanges) {
            MonthlyChargeReportDTO rangeSum = new MonthlyChargeReportDTO();

            // Initialize with zero values
            rangeSum.setTariff(BigDecimal.ZERO);
            rangeSum.setVat_collected(BigDecimal.ZERO);
            rangeSum.setAdministrative_charge(BigDecimal.ZERO);
            rangeSum.setPenalty_charge(BigDecimal.ZERO);
            rangeSum.setTotal_charges(BigDecimal.ZERO);
            rangeSum.setPrev_advance_payment(BigDecimal.ZERO);
            rangeSum.setTotal_charges_with_prev_advance(BigDecimal.ZERO);
            rangeSum.setTotal_credits(BigDecimal.ZERO);

            // Sum values for the current date range
            for (DailyChargeReport dailyReport : dailyChargeReport) {
                LocalDate reportDate = dailyReport.getTransaction_date();

                // Parse string dates to LocalDate objects
                LocalDate rangeStartDate = LocalDate.parse(range.getStartDate(), ISO_DATE_FORMATTER);
                LocalDate rangeEndDate = LocalDate.parse(range.getEndDate(), ISO_DATE_FORMATTER);

                // Check if the report date is within the current range (inclusive)
                if ((reportDate.isEqual(rangeStartDate) || reportDate.isAfter(rangeStartDate)) &&
                        (reportDate.isEqual(rangeEndDate) || reportDate.isBefore(rangeEndDate))) {

                    // Add values safely (handling null values)
                    rangeSum.setTariff(safeAdd(rangeSum.getTariff(), dailyReport.getTariff()));
                    rangeSum.setVat_collected(safeAdd(rangeSum.getVat_collected(), dailyReport.getVat_collected()));
                    rangeSum.setAdministrative_charge(
                            safeAdd(rangeSum.getAdministrative_charge(), dailyReport.getAdministrative_charge()));
                    rangeSum.setPenalty_charge(safeAdd(rangeSum.getPenalty_charge(), dailyReport.getPenalty_charge()));
                    rangeSum.setTotal_charges(safeAdd(rangeSum.getTotal_charges(), dailyReport.getTotal_charges()));
                    rangeSum.setPrev_advance_payment(
                            safeAdd(rangeSum.getPrev_advance_payment(), dailyReport.getPrev_advance_payment()));
                    rangeSum.setTotal_charges_with_prev_advance(safeAdd(rangeSum.getTotal_charges_with_prev_advance(),
                            dailyReport.getTotal_charges_with_prev_advance()));
                    rangeSum.setTotal_credits(safeAdd(rangeSum.getTotal_credits(), dailyReport.getTotal_credits()));
                }
            }

            result.add(rangeSum);
        }

        // Create and populate YearlyReportDTO
        YearlyReportDTO yearlyReport = new YearlyReportDTO();
        yearlyReport.setMonthlyChargeReport(result);
        yearlyReport.setCollectorPaymentMethodReport(collectorPaymentMethodReport);
        yearlyReport.setCancelledCharges(cancelledCharges);
        yearlyReport.setCancelledReceipts(cancelledReceipts);
        yearlyReport.setIndividualAdministrativeCharges(individualAdministrativeCharges);
        yearlyReport.setDiscountAmount(discountAmount);

        return yearlyReport;
    }

    /**
     * Safely adds two BigDecimal values, handling null values
     */
    private BigDecimal safeAdd(BigDecimal a, BigDecimal b) {
        if (a == null)
            a = BigDecimal.ZERO;
        if (b == null)
            b = BigDecimal.ZERO;
        return a.add(b);
    }

    public Page<CustomerDueDTO> getCustomersWhoHaveNotPaidSinceMonths(int monthsAgo, Pageable pageable) {
        Page<Object[]> results = ledgerEntryRepository.findCustomersWhoHaveNotPaidSinceMonths(monthsAgo, pageable);

        return results.map(row -> new CustomerDueDTO(
                (String) row[0], // customer_no
                (String) row[1], // customers_name_english
                (String) row[2], // mobile_number
                (String) row[3], // address_english
                (BigDecimal) row[4], // balance
                (BigDecimal) row[5] // overdue_months
        ));
    }

    public BalanceSummary getBalanceSummary() {
        return ledgerEntryRepository.getSumOfPositiveAndNegativeBalance();
    }

    public BigDecimal getTotalApplicablePenalty() {
        List<Charge> unpaidCharges = chargeRepository.findUnpaidPenaltyApplicableCharges().stream()
                .filter(charge -> charge instanceof MeterReadingCharge || charge instanceof AdministrativeCharge)
                .toList();
        if (unpaidCharges.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<Long> chargeIds = unpaidCharges.stream().map(Charge::getId).toList();
        Map<Long, BigDecimal> paidByCharge = new HashMap<>();
        chargePaymentRepository.sumPaidAmountsBatch(chargeIds).forEach(row ->
                paidByCharge.put(((Number) row[0]).longValue(), (BigDecimal) row[1]));

        Map<Long, BigDecimal> vatByCharge = new HashMap<>();
        vatRepository.findVatAmountsByChargeIds(chargeIds).forEach(row ->
                vatByCharge.put(((Number) row[0]).longValue(), (BigDecimal) row[1]));

        Map<Long, List<Rate>> ratesByCustomerType = new HashMap<>();
        List<Rate> fallbackRates = null;
        LocalDateTime now = LocalDateTime.now();
        BigDecimal totalPenalty = BigDecimal.ZERO;

        for (Charge charge : unpaidCharges) {
            BigDecimal unpaid = charge.getAmount().subtract(
                    paidByCharge.getOrDefault(charge.getId(), BigDecimal.ZERO));
            if (unpaid.compareTo(BigDecimal.ZERO) <= 0) continue;

            LocalDateTime assessedFrom = charge instanceof MeterReadingCharge meterCharge
                    ? meterCharge.getVerifiedDate()
                    : ((AdministrativeCharge) charge).getCreatedDate();
            long days = assessedFrom == null ? 0 : ChronoUnit.DAYS.between(assessedFrom, now) + 1;

            Long typeId = charge.getCustomer().getCustomerType() == null
                    ? null : charge.getCustomer().getCustomerType().getId();
            List<Rate> applicableRates = typeId == null ? List.of()
                    : ratesByCustomerType.computeIfAbsent(typeId, ignored ->
                            rateRepository.findByRateTypeAndCustomerTypeOrderByMinThresholdAsc(
                                    RateType.PENALTY, charge.getCustomer().getCustomerType()));
            if (applicableRates.isEmpty()) {
                if (fallbackRates == null) {
                    fallbackRates = rateRepository
                            .getByRateTypeOnlyWithoutCustomerTypeAndAmpereRating(RateType.PENALTY);
                }
                applicableRates = fallbackRates;
            }

            BigDecimal rate = applicableRates.stream()
                    .filter(candidate -> candidate.getMinThreshold() == null || days >= candidate.getMinThreshold())
                    .filter(candidate -> candidate.getMaxThreshold() == null || days <= candidate.getMaxThreshold())
                    .map(Rate::getValue)
                    .filter(Objects::nonNull)
                    .findFirst().orElse(BigDecimal.ZERO);
            BigDecimal penaltyBase = unpaid;
            if (charge instanceof MeterReadingCharge) {
                BigDecimal vatAmount = vatByCharge.getOrDefault(charge.getId(), BigDecimal.ZERO);
                if (vatAmount.compareTo(BigDecimal.ZERO) > 0 && charge.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    penaltyBase = unpaid.multiply(charge.getAmount().subtract(vatAmount)
                            .divide(charge.getAmount(), java.math.MathContext.DECIMAL128));
                }
            }
            totalPenalty = totalPenalty.add(penaltyBase.multiply(rate.divide(BigDecimal.valueOf(100)))
                    .setScale(0, RoundingMode.HALF_UP));
        }
        return totalPenalty;
    }

    public UnitConsumptionData getUnitConsumptionByYear(int year, int month) {

        int fiscalStartYear = (month >= 4) ? year : year - 1;
        int fiscalEndYear = fiscalStartYear + 1;

        List<Object[]> monthlyData = meterReadingChargeRepository.getMonthlyUnitConsumptionForFiscalYear(
                fiscalStartYear,
                fiscalEndYear);

        Long[] monthlyUnits = new Long[12];
        Arrays.fill(monthlyUnits, 0L);

        for (Object[] row : monthlyData) {
            int m = (int) row[0];
            Long units = (Long) row[1];

            int index = (m >= 4) ? (m - 4) : (m + 8);
            monthlyUnits[index] = units;
        }

        Long totalUnits = Arrays.stream(monthlyUnits).reduce(0L, (a, b) -> a + b);

        UnitConsumptionData data = new UnitConsumptionData();
        data.setTotalUnits(totalUnits);
        data.setMonthlyConsumption(Arrays.asList(monthlyUnits));

        return data;
    }

    public Branch getBranchDetails() {
        return branchRepository.findTopByOrderByIdAsc()
                .orElseThrow(() -> new RuntimeException("No branch data found"));
    }

    /**
     * Returns VAT invoices issued within the supplied date range. The issue date
     * is the meter-reading upload date used when the tax invoice number is assigned.
     */
    public List<VatIssuedInvoiceDTO> getVatIssuedInvoices(LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);

        return vatRepository.findIssuedInvoiceVats(
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay())
                .stream()
                .map(this::toVatIssuedInvoice)
                .toList();
    }

    /**
     * Produces the IRD VAT-issued summary grouped by the VAT percentage applied
     * to each invoice, followed by totals for the complete date range.
     */
    public VatIssuedReportDTO getVatIssuedReport(LocalDate startDate, LocalDate endDate) {
        List<VatIssuedInvoiceDTO> invoices = getVatIssuedInvoices(startDate, endDate);
        Map<BigDecimal, List<VatIssuedInvoiceDTO>> invoicesByVatRule = invoices.stream()
                .collect(Collectors.groupingBy(
                        VatIssuedInvoiceDTO::vatPercent,
                        TreeMap::new,
                        Collectors.toList()));

        List<VatRuleBreakdownDTO> vatRuleBreakdown = invoicesByVatRule.entrySet().stream()
                .map(entry -> {
                    VatIssuedSummaryDTO totals = summarizeIssuedInvoices(entry.getValue());
                    return new VatRuleBreakdownDTO(
                            entry.getKey(),
                            totals.invoiceCount(),
                            totals.taxableAmount(),
                            totals.vatAmount(),
                            totals.vatExemptAmount(),
                            totals.invoiceTotal());
                })
                .toList();

        return new VatIssuedReportDTO(
                startDate,
                endDate,
                vatRuleBreakdown,
                summarizeIssuedInvoices(invoices));
    }

    private VatIssuedInvoiceDTO toVatIssuedInvoice(Vat vat) {
        MeterReadingCharge charge = vat.getCharge();
        var customer = charge.getCustomer();
        String periodLabel = charge.getMonth() + "/" + charge.getYear();
        BigDecimal taxableAmount = money(vat.getTaxableAmount());
        BigDecimal vatAmount = money(vat.getVatAmount());
        BigDecimal invoiceTotal = money(charge.getAmount());
        BigDecimal vatExemptAmount = invoiceTotal
                .subtract(taxableAmount)
                .subtract(vatAmount);

        return new VatIssuedInvoiceDTO(
                charge.getInvoiceNumber(),
                customer == null ? null : customer.getCustomerNo(),
                customer == null ? null : customer.getCustomersNameEnglish(),
                customer == null ? null : customer.getAddressEnglish(),
                customer == null ? null : customer.getPanNumber(),
                periodLabel,
                charge.getConsumptionUnits(),
                taxableAmount,
                money(vat.getVatPercent()),
                vatAmount,
                invoiceTotal,
                toBs(charge.getUploadDate()),
                ChargeDescriptionFormatter.format(charge),
                charge.getPrintCount(),
                copyLabelFor(charge.getPrintCount()),
                vatExemptAmount);
    }

    private VatIssuedSummaryDTO summarizeIssuedInvoices(List<VatIssuedInvoiceDTO> invoices) {
        return new VatIssuedSummaryDTO(
                invoices.size(),
                sumIssuedAmount(invoices, VatIssuedInvoiceDTO::taxableAmount),
                sumIssuedAmount(invoices, VatIssuedInvoiceDTO::vatAmount),
                sumIssuedAmount(invoices, VatIssuedInvoiceDTO::vatExemptAmount),
                sumIssuedAmount(invoices, VatIssuedInvoiceDTO::invoiceTotal));
    }

    private BigDecimal sumIssuedAmount(
            List<VatIssuedInvoiceDTO> invoices,
            java.util.function.Function<VatIssuedInvoiceDTO, BigDecimal> amountExtractor) {
        return invoices.stream()
                .map(amountExtractor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal amount) {
        return amount == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : amount.setScale(2, RoundingMode.HALF_UP);
    }

    private String toBs(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        try {
            BSDate bs = BSDateConverter.convertToBS(
                    dateTime.getYear(), dateTime.getMonthValue(), dateTime.getDayOfMonth());
            return String.format("%04d-%02d-%02d", bs.getBsYear(), bs.getBsMonth(), bs.getBsDay());
        } catch (Exception e) {
            return dateTime.toLocalDate().toString();
        }
    }

    private String copyLabelFor(int printCount) {
        return printCount > 1
                ? "Copy of Original (" + (printCount - 1) + ")"
                : null;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("startDate and endDate are required");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("startDate must be on or before endDate");
        }
    }

}

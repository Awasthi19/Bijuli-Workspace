package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Set;
import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.reportdto.BalanceSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectionSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.CustomerDueDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyChargeReport;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyChargeReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReceiptDetailDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.LedgerReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MeterReadingDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MiniReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MiniYearlyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyChargeReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyRange;
import com.psi.Bijuli_Workspace.dto.reportdto.ReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.UnpaidList;
import com.psi.Bijuli_Workspace.dto.reportdto.YearlyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ReceiptSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CollectorPaymentMethodReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledChargeDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CancelledReceiptDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.IndividualAdminChargesDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.Discount;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.repository.BranchRepository;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;
import com.psi.Bijuli_Workspace.repository.ChargeReportRepository;
import com.psi.Bijuli_Workspace.repository.DiscountRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class ReportService {

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private ChargeReportRepository chargeReportRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private DiscountRepository discountRepository;

    private static final DateTimeFormatter ISO_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public List<MeterReadingDTO> getMeterReadingDetails(Long customerId) {
        List<MeterReadingCharge> readings = meterReadingChargeRepository.getTop12MeterReadings(customerId);
        return convertToMeterReadingDTOList(readings);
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
     * Converts a list of MeterReadingCharge objects to MeterReadingDTO objects
     */
    private List<MeterReadingDTO> convertToMeterReadingDTOList(List<MeterReadingCharge> readings) {
        List<MeterReadingDTO> dtoList = new ArrayList<>();

        for (MeterReadingCharge reading : readings) {
            MeterReadingDTO dto = new MeterReadingDTO();

            // Set basic reading information
            dto.setYear(reading.getYear());
            dto.setMonth(reading.getMonth());
            dto.setCurrentReading(reading.getReading());

            // If this is not the first reading, get previous reading from the next entry in
            // the list
            // Note: This assumes the list is sorted by date descending
            if (readings.indexOf(reading) < readings.size() - 1) {
                MeterReadingCharge prevReading = readings.get(readings.indexOf(reading) + 1);
                dto.setPreviousReading(prevReading.getReading());
            } else {
                // For the oldest reading in our list, we don't have previous data
                dto.setPreviousReading(0); // Or handle this case differently as needed
            }

            // Set consumption units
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

            // Process payments
            processMeterReadingPayments(dto, reading);

            dtoList.add(dto);
        }

        return dtoList;
    }

    /**
     * Process payments for a meter reading and updates the DTO
     */
    private void processMeterReadingPayments(MeterReadingDTO dto, MeterReadingCharge reading) {
        List<ChargePayment> payments = reading.getPayments();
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

    public List<LedgerReportDTO> getLedgerDetails(Long customerId) {
        List<LedgerEntry> ledgerEntries = ledgerEntryRepository.getTop12LedgerEntries(customerId);
        return convertToLedgerReportDTOList(ledgerEntries);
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
            } else if (entry.getReceiptNumber() != null) {
                // This is a payment entry
                dto.setReceiptId(entry.getReceiptNumber().getId());
                dto.setIsCancelled(entry.getReceiptNumber().isCancelled());
                dto.setCancellationDate(entry.getReceiptNumber().getCancelledDate());
            } else {
                // This is a discount entry - find the corresponding discount
                Discount discount = discountRepository.findByLedgerEntryId(entry.getId());
                if (discount != null) {
                    dto.setDiscountId(discount.getId());
                    dto.setDiscountReason(discount.getReason());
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

        // Process charge-related entries
        if (entry.getCharge() != null) {
            if (entry.getCharge().isCancelled()) {
                remarks.append("CANCELLED: ");
            }

            if (entry.getCharge() instanceof MeterReadingCharge) {
                MeterReadingCharge meterCharge = (MeterReadingCharge) entry.getCharge();
                remarks.append("Electricity Charge: ")
                        .append(meterCharge.getMonth())
                        .append("/")
                        .append(meterCharge.getYear())
                        .append(" [")
                        .append(meterCharge.getConsumptionUnits())
                        .append(" units]");
            } else if (entry.getCharge() instanceof PenaltyCharge) {
                PenaltyCharge penaltyCharge = (PenaltyCharge) entry.getCharge();
                remarks.append("Penalty: ")
                        .append(penaltyCharge.getMeterReadingCharge().getMonth())
                        .append("/")
                        .append(penaltyCharge.getMeterReadingCharge().getYear());
            } else if (entry.getCharge() instanceof AdministrativeCharge) {
                AdministrativeCharge adminCharge = (AdministrativeCharge) entry.getCharge();
                remarks.append(adminCharge.getDescription());
            }
        }
        // Process payment-related entries
        else if (entry.getReceiptNumber() != null) {
            if (entry.getReceiptNumber().isCancelled()) {
                remarks.append("CANCELLED: ");
            }
            remarks.append("Payment: ").append(entry.getReceiptNumber().getName());
        }
        // Process discount entries
        else {
            Discount discount = discountRepository.findByLedgerEntryId(entry.getId());
            if (discount != null) {
                remarks.append("Discount: ").append(discount.getReason());
            } else {
                remarks.append("Unknown transaction type");
            }
        }

        return remarks.toString();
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
                    dto.setAdministrative_charge(report.getAdministrative_charge());
                    dto.setPenalty_charge(report.getPenalty_charge());
                    dto.setTotal_charges(report.getTotal_charges());
                    dto.setPrev_advance_payment(report.getPrev_advance_payment());
                    dto.setTotal_charges_with_prev_advance(report.getTotal_charges_with_prev_advance());
                    dto.setTotal_credits(report.getTotal_credits());

                    return dto;
                })
                .collect(Collectors.toList());

        List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport = chargeReportRepository
                .getCollectorPaymentMethodSummary(startDate, endDate);
        List<CancelledChargeDTO> cancelledCharges = chargeReportRepository
                .findChargesInDateRange(startDate, endDate);
        List<CancelledReceiptDTO> cancelledReceipts = chargeReportRepository
                .findCancelledReceipts(startDate, endDate);
        List<IndividualAdminChargesDTO> individualAdministrativeCharges = chargeReportRepository
                .findIndividualAdministrativeCharges(startDate, endDate);

        // get the discount for the date range
        BigDecimal discountAmount = chargeReportRepository.getDiscountSumAmountByDateBetween(startDate, endDate);

        ReportDTO reportDTO = new ReportDTO(dailyChargeReportDTOs, collectorPaymentMethodReport, cancelledCharges,
                cancelledReceipts, individualAdministrativeCharges, discountAmount);
        return reportDTO;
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
        List<CollectorPaymentMethodReportDTO> collectorPaymentMethodReport = chargeReportRepository
                .getCollectorPaymentMethodSummary(yearStartDate, yearEndDate);
        List<CancelledChargeDTO> cancelledCharges = chargeReportRepository
                .findChargesInDateRange(yearStartDate, yearEndDate);
        List<CancelledReceiptDTO> cancelledReceipts = chargeReportRepository
                .findCancelledReceipts(yearStartDate, yearEndDate);
        List<IndividualAdminChargesDTO> individualAdministrativeCharges = chargeReportRepository
                .findIndividualAdministrativeCharges(yearStartDate, yearEndDate);
        BigDecimal discountAmount = chargeReportRepository
                .getDiscountSumAmountByDateBetween(yearStartDate, yearEndDate);

        BalanceSummary balanceSummary = ledgerEntryRepository.getSumOfPositiveAndNegativeBalance();

        List<MonthlyChargeReportDTO> result = new ArrayList<>();

        for (MonthlyRange range : monthRanges) {
            MonthlyChargeReportDTO rangeSum = new MonthlyChargeReportDTO();

            // Initialize with zero values
            rangeSum.setTariff(BigDecimal.ZERO);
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

        yearlyReport.setBalanceSummary(balanceSummary);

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

    public List<UnpaidList> getUnpaidCustomersList(Integer month) {
        List<UnpaidList> unpaidCustomers = new ArrayList<>();

        List<Long> customerIds = ledgerEntryRepository.findCustomerIdsWithPaymentsInOrAfterMonth(month);

        for (Long customerId : customerIds) {
            // Get the latest ledger entry to check current balance
            LedgerEntry latestEntry = ledgerEntryRepository.findLastPaymentByCustomerId(customerId);

            // If there's a balance due (positive balance in the ledger means customer owes
            // money)
            if (latestEntry != null && latestEntry.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                Customer customer = latestEntry.getCustomer();

                UnpaidList unpaidCustomer = new UnpaidList(customer.getCustomersNameEnglish(),
                        latestEntry.getBalance());
                unpaidCustomer.setCustomerId(customer.getCustomerNo());
                unpaidCustomer.setPhoneNumber(customer.getMobileNumber());
                unpaidCustomer.setAddress(customer.getAddressEnglish());

                unpaidCustomers.add(unpaidCustomer);
            }
        }

        return unpaidCustomers;
    }

    public List<CustomerDueDTO> getCustomerDueInfoWithPaymentNMonthsAgo(int monthsAgo) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusMonths(monthsAgo).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime end = start.withDayOfMonth(start.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59)
                .withSecond(59);

        List<LedgerEntry> entries = ledgerEntryRepository.findByCreditGreaterThanAndDateBetween(BigDecimal.ZERO, start,
                end);

        // Use a Set to avoid duplicate customers
        Set<Customer> customers = entries.stream()
                .map(LedgerEntry::getCustomer)
                .collect(Collectors.toSet());

        List<CustomerDueDTO> result = new ArrayList<>();
        for (Customer customer : customers) {
            BigDecimal due = ledgerUtils.calculateCustomerBalance(customer);
            result.add(new CustomerDueDTO(
                    customer.getCustomerNo(),
                    customer.getCustomersNameEnglish(),
                    customer.getMobileNumber(),
                    customer.getAddressEnglish(),
                    due));
        }

        return result;
    }

    public BalanceSummary getBalanceSummary() {
        return ledgerEntryRepository.getSumOfPositiveAndNegativeBalance();
    }

    public Branch getBranchDetails() {
        return branchRepository.findTopByOrderByIdAsc()
                .orElseThrow(() -> new RuntimeException("No branch data found"));
    }

}
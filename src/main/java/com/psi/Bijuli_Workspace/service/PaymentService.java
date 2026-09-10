package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.config.FonepayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.FonepayRestClientConfig;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.config.RestClientConfig;
import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePayment;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePaymentForKhalti;
import com.psi.Bijuli_Workspace.dto.TransactionDTO;
import com.psi.Bijuli_Workspace.enums.ChargeDisplayType;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.model.IdempotencyKey;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.DateFormatterUtil;
import com.psi.Bijuli_Workspace.utils.FonepayCallbackUtil;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
import com.psi.Bijuli_Workspace.utils.NepalPayReportUtil;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;

@Service
public class PaymentService {

    @Autowired
    private FonepayRestClientConfig fonepayRestClientConfig;

    @Autowired
    private FonepayConfigurationProperties fonepayConfig;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private ReceiptNumberRepository receiptNumberRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private VatService vatService;

    @Autowired
    private CustomerQRRepository customerQRRepository;

    @Autowired
    private NepalPayConfigurationProperties nepalPayConfig;

    @Autowired
    private RestClientConfig restClientConfig;

    @Autowired
    private NumberGenerator receiptGenerator;

    @Autowired
    private IdempotencyService idempotencyService;

    @Autowired
    private ObjectMapper objectMapper;

    @Transactional
    protected PaidBillDTO processPaymentInternal(Long customerId, BigDecimal paymentAmount, String paidBy,
            String paymentMethod) {
        if (customerId == null) {
            throw new IllegalArgumentException("Customer ID cannot be null");
        }
        Customer customer = customerRepository.findByIdForUpdate(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);
        ReceiptNumber receiptNumber = receiptGenerator.generateReceiptNumber(paymentMethod);

        LedgerEntry paymentEntry = new LedgerEntry();
        paymentEntry.setCustomer(customer);
        paymentEntry.setDebit(BigDecimal.ZERO);
        paymentEntry.setCredit(paymentAmount);
        paymentEntry.setEntryBy(paidBy);
        paymentEntry.setReceiptNumber(receiptNumber);

        StringBuilder paymentRemarks = new StringBuilder();

        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        BigDecimal remainingPayment = paymentAmount;
        BigDecimal totalPenalty = BigDecimal.ZERO;
        List<Charge> newlyCreatedPenalties = new ArrayList<>();

        // Process unpaid charges
        for (Charge charge : unpaidCharges) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0)
                break;

            BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());

            BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;

            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);

            // Ensure charge is flushed BEFORE penalty creation
            chargeRepository.saveAndFlush(charge);

            if (charge.isPenaltyApplicable()) {

                BigDecimal penalty = ledgerUtils.calculatePenaltyForCharge(charge, amountToPay);

                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    PenaltyCharge penaltyCharge = createPenaltyCharge(customer, penalty, charge, receiptNumber);

                    newlyCreatedPenalties.add(penaltyCharge);
                    totalPenalty = totalPenalty.add(penalty);
                }
            }

            ChargePayment cp = new ChargePayment();
            cp.setCharge(charge);
            cp.setAmount(amountToPay);
            cp.setPaidDate(LocalDateTime.now());
            cp.setReceiptNumber(receiptNumber);
            charge.addPayment(cp);

            BigDecimal newTotalPaid = totalPaid.add(amountToPay);

            if (newTotalPaid.compareTo(charge.getAmount()) >= 0) {
                charge.setPaid(true);
                charge.setPaidDate(LocalDateTime.now());
            }

            remainingPayment = remainingPayment.subtract(amountToPay);
            paymentRemarks.append("Paid Charge #").append(charge.getId()).append(" (").append(amountToPay)
                    .append("), ");
        }

        // Process penalty charges
        for (Charge penaltyCharge : newlyCreatedPenalties) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0)
                break;

            BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(penaltyCharge.getId());

            BigDecimal unpaidAmount = penaltyCharge.getAmount().subtract(totalPaid);

            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);

            ChargePayment cp = new ChargePayment();
            cp.setCharge(penaltyCharge);
            cp.setAmount(amountToPay);
            cp.setPaidDate(LocalDateTime.now());
            cp.setReceiptNumber(receiptNumber);
            penaltyCharge.addPayment(cp);

            BigDecimal newTotalPaid = totalPaid.add(amountToPay);

            if (newTotalPaid.compareTo(penaltyCharge.getAmount()) >= 0) {
                penaltyCharge.setPaid(true);
                penaltyCharge.setPaidDate(LocalDateTime.now());
            }

            remainingPayment = remainingPayment.subtract(amountToPay);
            paymentRemarks.append("Paid Penalty Charge #").append(penaltyCharge.getId()).append(" (")
                    .append(amountToPay).append("), ");
        }

        // Set final balance just once with full penalty accounted
        paymentEntry.setBalance(currentBalance.subtract(paymentAmount).add(totalPenalty));
        paymentEntry.setDate(LocalDateTime.now().plusSeconds(5));

        ledgerEntryRepository.save(paymentEntry);
        chargeRepository.saveAll(unpaidCharges);
        chargeRepository.saveAll(newlyCreatedPenalties);

        if (remainingPayment.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Remaining amount " + remainingPayment + " recorded as advance payment");
        }

        return getPaidBillByReceiptId(receiptNumber.getId(), customerId);
    }

    @Transactional
    public PaidBillDTO processPaymentIdempotent(
            String idempotencyKey,
            String requestPath,
            Long customerId,
            BigDecimal amount,
            String paidBy,
            String paymentMethod) throws JsonProcessingException {

        // 1️⃣ Check cached response
        Optional<IdempotencyKey> cached = idempotencyService.getCachedResponse(idempotencyKey);

        if (cached.isPresent() && cached.get().getResponseBody() != null) {
            try {
                return objectMapper.readValue(
                        cached.get().getResponseBody(),
                        PaidBillDTO.class);
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse cached response", e);
            }
        }

        // 2️⃣ Claim idempotency key (atomic)
        boolean claimed = idempotencyService.claimIdempotencyKey(idempotencyKey, requestPath);

        if (!claimed) {
            throw new IllegalStateException("Payment already in progress");
        }

        try {
            // 3️⃣ Execute core business logic
            PaidBillDTO result = processPaymentInternal(
                    customerId,
                    amount,
                    paidBy,
                    paymentMethod);

            // 4️⃣ Cache success
            idempotencyService.saveResponse(
                    idempotencyKey,
                    HttpStatus.OK.value(),
                    objectMapper.writeValueAsString(result));

            return result;

        } catch (Exception e) {

            // 5️⃣ Cache failure too
            idempotencyService.saveResponse(
                    idempotencyKey,
                    HttpStatus.INTERNAL_SERVER_ERROR.value(),
                    e.getMessage());

            throw e;
        }
    }

    /**
     * Fetches payment details for a customer including:
     * - Current due amount (balance)
     * - Total pending penalty amount
     * - Recent transactions since the last payment
     * 
     * @param customerId The ID of the customer
     * @return PaymentDetailDTO containing the payment details
     */
    @Transactional
    public PaymentDetailDTO getPaymentDetails(Long customerId) {
        // Verify customer exists
        Customer customer = getCustomer(customerId);

        // Get current balance (due amount)
        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);

        // Calculate total penalty amount dynamically
        BigDecimal penaltyAmount = calculatePenaltyAmount(customerId);

        // Get the latest transactions for the customer
        List<TransactionDTO> recentTransactions = getRecentTransactions(customerId);

        // Create and return the DTO
        PaymentDetailDTO paymentDetail = new PaymentDetailDTO();
        BigDecimal dueAmount = currentBalance.add(penaltyAmount).setScale(0, RoundingMode.HALF_UP);
        paymentDetail.setDueAmount(dueAmount);
        paymentDetail.setPenaltyAmount(penaltyAmount);
        paymentDetail.setRecentTransactions(recentTransactions);

        return paymentDetail;
    }

    private Customer getCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
    }

    private BigDecimal calculatePenaltyAmount(Long customerId) {
        BigDecimal penaltyAmount = BigDecimal.ZERO;
        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        for (Charge charge : unpaidCharges) {
            if (charge.isPenaltyApplicable()) {
                BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    penaltyAmount = penaltyAmount.add(penalty);
                }
            }
        }
        return penaltyAmount;
    }

    private List<TransactionDTO> getRecentTransactions(Long customerId) {
        return ledgerEntryRepository.getTop3Transaction(customerId)
                .stream()
                .map(entry -> {
                    TransactionDTO transaction = new TransactionDTO();

                    // Convert transaction date to BSDate
                    BSDate bsDate = BSDateConverter.convertToBS(
                            entry.getDate().getYear(),
                            entry.getDate().getMonthValue(),
                            entry.getDate().getDayOfMonth());
                    transaction.setDate(bsDate);

                    // Calculate amount
                    BigDecimal debit = Optional.ofNullable(entry.getDebit()).orElse(BigDecimal.ZERO);
                    BigDecimal credit = Optional.ofNullable(entry.getCredit()).orElse(BigDecimal.ZERO);
                    transaction.setAmount(debit.subtract(credit));

                    // Initialize description and reference
                    String description = "Unknown Charge Type";
                    String reference = null;

                    if (entry.getReceiptNumber() != null) {
                        ReceiptNumber receipt = entry.getReceiptNumber();
                        description = "Customer Payment";
                        reference = receipt.getName();

                        if (receipt.isCancelled()) {
                            description += " (Cancelled)";
                            // Optional: append cancelled date
                            // reference += " [" +
                            // DateFormatterUtil.formatToBSWithTime(receipt.getCancelledDate()) + "]";
                        }

                    } else if (entry.getCharge() != null) {
                        Object charge = entry.getCharge();

                        if (charge instanceof MeterReadingCharge meterCharge) {
                            description = "Electricity Charge : " + meterCharge.getMonth() + "/" + meterCharge.getYear()
                                    + " [" + meterCharge.getConsumptionUnits() + " units]";
                            reference = String.valueOf(meterCharge.getConsumptionUnits());

                            if (meterCharge.isCancelled()) {
                                description += " (Cancelled)";
                            }

                        } else if (charge instanceof AdministrativeCharge adminCharge) {
                            description = "Administrative Charge: " + adminCharge.getDescription();

                            if (adminCharge.isCancelled()) {
                                description += " (Cancelled)";
                            }
                        } else if (charge instanceof PenaltyCharge pc) {

                            Charge source = pc.getSourceCharge();

                            if (source instanceof MeterReadingCharge meterCharge) {
                                description = "Penalty Charge : Electricity "
                                        + meterCharge.getMonth() + "/"
                                        + meterCharge.getYear() + " ["
                                        + meterCharge.getConsumptionUnits() + " units]";

                            } else if (source instanceof AdministrativeCharge adminCharge) {
                                description = "Penalty Charge : Administrative - "
                                        + adminCharge.getDescription();
                            }

                            ReceiptNumber pr = pc.getReceiptNumber();
                            reference = (pr != null) ? pr.getName() : "SYSTEM";

                            if (pc.isCancelled()) {
                                description += " (Cancelled)";
                            }
                        }

                    }

                    transaction.setDescription(description);
                    transaction.setReference(reference);

                    return transaction;
                })
                .collect(Collectors.toList());
    }

    /**
     * Fetch a list of unpaid charges with unpaid amount and dynamic penalty amounts
     * for a customer - matching the payment processing logic
     * 
     * Note: This method checks for unpaid QR codes and may process payments if
     * found,
     * so it requires a read-write transaction.
     */
    @Transactional
    public PaymentDetailsForOnlinePayment getPaymentDetailsForOnlinePayment(Long searchId, String tenant)
            throws JsonProcessingException {

        try {
            Optional<Customer> customerOpt = customerRepository.findByCustomerNoNumeric(searchId);
            Customer customer = customerOpt
                    .orElseThrow(() -> new RuntimeException("Customer not found with customer number: " + searchId));

            Long customerId = customer.getId();
            List<CustomerQR> listofcustomerqr = customerQRRepository
                    .findByCustomerIdAndStatus(customerId, CustomerQR.QRStatus.UNPAID);
            if (!listofcustomerqr.isEmpty()) {
                for (CustomerQR customerQR : listofcustomerqr) {
                    try {
                        switch (customerQR.getPaymentMethod()) {
                            case NEPALPAY -> {
                                if (!hasNepalPayConfig(tenant)) {
                                    continue;
                                }
                                RestClient client = restClientConfig.restClientForTenant(tenant);
                                
                                NepalPayReportUtil.getSingleTransactionReport(
                                        customerQR.getValidationTraceId(),
                                        tenant, client, nepalPayConfig,
                                        customerQRRepository, this);
                            
                            }
                            case FONEPAY -> {
                                if (!hasFonepayConfig(tenant)) {
                                    
                                    continue;
                                }
                                FonepayCallbackUtil.checkQrPaymentStatus(
                                        customerQR.getValidationTraceId(),
                                        tenant, fonepayRestClientConfig, fonepayConfig,
                                        customerQRRepository, this);
                                
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("[topay-online] QR status check failed; continuing. qrId="
                                + customerQR.getId()
                                + ", method=" + customerQR.getPaymentMethod()
                                + ", message=" + e.getMessage());
                    }
                }
            }

            // Get unpaid charges
            List<Charge> unpaidCharges = chargeRepository
                    .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);
            System.out.println("[topay-online] unpaid charge count=" + unpaidCharges.size());

            List<PaymentDetailsForOnlinePayment.ChargeDetail> chargeDetails = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;

            // Process unpaid charges (matching payment logic)
            for (Charge charge : unpaidCharges) {

                BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());
                BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);
                System.out.println("[topay-online] chargeId=" + charge.getId()
                        + ", type=" + charge.getClass().getSimpleName()
                        + ", amount=" + charge.getAmount()
                        + ", totalPaid=" + totalPaid
                        + ", unpaidAmount=" + unpaidAmount
                        + ", penaltyApplicable=" + charge.isPenaltyApplicable());

                if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("[topay-online] skipping fully paid/non-positive chargeId=" + charge.getId());
                    continue;
                }

                // Build charge description
                String description = buildChargeDescription(charge);
                BigDecimal chargeAmount = unpaidAmount;

                // Add main charge detail
                PaymentDetailsForOnlinePayment.ChargeDetail detail = new PaymentDetailsForOnlinePayment.ChargeDetail();
                detail.setId(String.valueOf(charge.getId()));
                detail.setDescription(description);
                detail.setAmount(chargeAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
                chargeDetails.add(detail);

                totalAmount = totalAmount.add(chargeAmount);
                System.out.println("[topay-online] added charge detail id=" + detail.getId()
                        + ", amount=" + detail.getAmount()
                        + ", runningTotal=" + totalAmount);

                // Calculate and add dynamic penalty if applicable
                if (charge.isPenaltyApplicable()) {
                    BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);
                    System.out.println("[topay-online] calculated penalty for chargeId=" + charge.getId()
                            + ", penalty=" + penalty);

                    if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                        String penaltyDescription = buildPenaltyDescription(charge);

                        PaymentDetailsForOnlinePayment.ChargeDetail penaltyDetail = new PaymentDetailsForOnlinePayment.ChargeDetail();
                        penaltyDetail.setId("penalty_" + charge.getId());
                        penaltyDetail.setDescription(penaltyDescription);
                        penaltyDetail.setAmount(penalty.setScale(2, RoundingMode.HALF_UP).doubleValue());
                        chargeDetails.add(penaltyDetail);

                        totalAmount = totalAmount.add(penalty);
                        System.out.println("[topay-online] added penalty detail id=" + penaltyDetail.getId()
                                + ", amount=" + penaltyDetail.getAmount()
                                + ", runningTotal=" + totalAmount);
                    }
                }
            }

            // Build final response
            PaymentDetailsForOnlinePayment result = new PaymentDetailsForOnlinePayment();
            result.setCustomerName(customer.getCustomersNameEnglish());
            result.setAddress(customer.getAddressEnglish());
            result.setMeterSerialNumber(customer.getMeterSerial());
            result.setCustomerType(customer.getCustomerType().getCustomerTypeName());
            result.setBillAmount(totalAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
            result.setCharges(chargeDetails);
            System.out.println("[topay-online] SUCCESS billAmount=" + result.getBillAmount()
                    + ", chargeDetailCount=" + chargeDetails.size());

            return result;
        } catch (Exception e) {
            System.out.println("[topay-online] ERROR searchId=" + searchId
                    + ", tenant=" + tenant
                    + ", message=" + e.getMessage());
            e.printStackTrace(System.out);
            throw e;
        }
    }

    private boolean hasNepalPayConfig(String tenant) {
        return nepalPayConfig.getTenants() != null && nepalPayConfig.getTenants().containsKey(tenant);
    }

    private boolean hasFonepayConfig(String tenant) {
        return fonepayConfig.getTenants() != null && fonepayConfig.getTenants().containsKey(tenant);
    }

    /**
     * Get payment details for online payment - KHALTI
     */
    @Transactional
    public PaymentDetailsForOnlinePaymentForKhalti getPaymentDetailsForOnlinePaymentForKhalti(Long searchId,
            String tenant)
            throws JsonProcessingException {

        Optional<Customer> customerOpt = customerRepository.findByCustomerNoNumeric(searchId);

        Customer customer = customerOpt
                .orElseThrow(() -> new RuntimeException("Customer not found with customer number: " + searchId));

        Long customerId = customer.getId();

        // Get unpaid charges
        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        List<PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail> chargeDetails = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Process unpaid charges (matching payment logic)
        for (Charge charge : unpaidCharges) {

            BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());
            BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;

            // Build charge description
            String description = buildChargeDescription(charge);
            BigDecimal chargeAmount = unpaidAmount;

            // Add main charge detail
            PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail detail = new PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail();
            detail.setId(String.valueOf(charge.getId()));
            detail.setDescription(description);
            detail.setAmount(chargeAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
            chargeDetails.add(detail);

            totalAmount = totalAmount.add(chargeAmount);

            // Calculate and add dynamic penalty if applicable
            if (charge.isPenaltyApplicable()) {
                BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);

                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    String penaltyDescription = buildPenaltyDescription(charge);

                    PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail penaltyDetail = new PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail();
                    penaltyDetail.setId("penalty_" + charge.getId());
                    penaltyDetail.setDescription(penaltyDescription);
                    penaltyDetail.setAmount(penalty.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    chargeDetails.add(penaltyDetail);

                    totalAmount = totalAmount.add(penalty);
                }
            }
        }

        // Build final response
        PaymentDetailsForOnlinePaymentForKhalti result = new PaymentDetailsForOnlinePaymentForKhalti();
        result.setCustomerId(customerId);
        result.setCustomerNo(customer.getCustomerNo());
        result.setCustomerName(customer.getCustomersNameEnglish());
        result.setAddress(customer.getAddressEnglish());
        result.setMeterSerialNumber(customer.getMeterSerial());
        result.setCustomerType(customer.getCustomerType().getCustomerTypeName());
        result.setBillAmount(totalAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
        result.setCharges(chargeDetails);

        return result;
    }

    /**
     * Helper method to build charge description
     */
    private String buildChargeDescription(Charge charge) {
        if (charge instanceof MeterReadingCharge mc) {
            return "Electricity Charge: " + mc.getMonth() + "/" + mc.getYear()
                    + " [" + mc.getConsumptionUnits() + " units]";
        } else if (charge instanceof AdministrativeCharge ac) {
            return "Administrative Charge: " + ac.getDescription();
        } else if (charge instanceof PenaltyCharge pc) {
            // Already-persisted penalty charges (e.g. partially paid, carried over)
            Charge source = pc.getSourceCharge();
            if (source instanceof MeterReadingCharge mc) {
                return "Penalty Charge: Electricity " + mc.getMonth() + "/"
                        + mc.getYear() + " [" + mc.getConsumptionUnits() + " units]";
            } else if (source instanceof AdministrativeCharge ac) {
                return "Penalty Charge: Administrative - " + ac.getDescription();
            }
            return "Penalty Charge";
        }
        return "Charge #" + charge.getId();
    }

    /**
     * Helper method to build penalty description
     */
    private String buildPenaltyDescription(Charge sourceCharge) {
        if (sourceCharge instanceof MeterReadingCharge mc) {
            return "Penalty Charge: Electricity " + mc.getMonth() + "/"
                    + mc.getYear() + " [" + mc.getConsumptionUnits() + " units]";
        } else if (sourceCharge instanceof AdministrativeCharge ac) {
            return "Penalty Charge: Administrative - " + ac.getDescription();
        }
        return "Penalty Charge #" + sourceCharge.getId();
    }

    private PenaltyCharge createPenaltyCharge(Customer customer, BigDecimal penalty,
            Charge sourceCharge, ReceiptNumber receiptNumber) {
        System.out.println("Penalty charge created for customer: " + customer.getCustomersNameEnglish()
                + " with penalty: " + penalty);
        PenaltyCharge penaltyCharge = new PenaltyCharge();
        penaltyCharge.setCustomer(customer);
        penaltyCharge.setAmount(penalty);
        penaltyCharge.setReceiptNumber(receiptNumber);
        penaltyCharge.setSourceCharge(sourceCharge);

        chargeRepository.save(penaltyCharge);
        ledgerUtils.addChargeToLedger(penaltyCharge, "System");
        return penaltyCharge;
    }

    // ====================================================================
    // ================== 🔥 MODIFIED METHODS START =======================
    // ====================================================================

    public PaidBillDTO getPaidBillByReceiptName(String receiptNumber) {

        ReceiptNumber receiptNumberObj = receiptNumberRepository.findByName(receiptNumber);
        if (receiptNumberObj == null) {
            throw new RuntimeException("Receipt not found: " + receiptNumber);
        }

        LedgerEntry paymentEntry = ledgerEntryRepository
                .findFirstByReceiptNumberAndCreditGreaterThanOrderByDateAscIdAsc(receiptNumberObj, BigDecimal.ZERO)
                .orElseThrow(() -> new RuntimeException("Payment entry not found"));

        Customer customer = paymentEntry.getCustomer();
        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);

        PaidBillDTO paidBill = buildBasePaidBill(paymentEntry, customer);
        paidBill.setChargePayments(buildChargeRows(chargePayments, paidBill));

        return paidBill;
    }

    public PaidBillDTO getPaidBillByReceiptId(Long receiptId, Long customerId) {

        ReceiptNumber receiptNumberObj = receiptNumberRepository.findById(receiptId)
                .orElseThrow(() -> new RuntimeException("Receipt ID not found: " + receiptId));

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        LedgerEntry paymentEntry = ledgerEntryRepository
                .findFirstByReceiptNumberAndCreditGreaterThanOrderByDateAscIdAsc(receiptNumberObj, BigDecimal.ZERO)
                .orElseThrow(() -> new RuntimeException("Payment entry not found"));

        if (!paymentEntry.getCustomer().getId().equals(customerId)) {
            throw new RuntimeException("Receipt does not belong to customer ID: " + customerId);
        }

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);

        PaidBillDTO paidBill = buildBasePaidBill(paymentEntry, customer);
        paidBill.setChargePayments(buildChargeRows(chargePayments, paidBill));

        return paidBill;
    }

    // ====================================================================
    // ================== 🔥 NEW HELPER METHODS ============================
    // ====================================================================

    private PaidBillDTO buildBasePaidBill(LedgerEntry paymentEntry, Customer customer) {
        PaidBillDTO paidBill = new PaidBillDTO();
        paidBill.setReceiptNumber(paymentEntry.getReceiptNumber().getName());
        paidBill.setTotalAmount(paymentEntry.getCredit());
        paidBill.setCustomerId(customer.getId());
        paidBill.setBalanceAfterPayment(paymentEntry.getBalance());
        paidBill.setCustomerName(customer.getCustomersNameEnglish());
        paidBill.setCustomerNo(customer.getCustomerNo());
        paidBill.setMobileNumber(customer.getMobileNumber());
        paidBill.setAddress(customer.getAddressEnglish());
        paidBill.setReceivedBy(paymentEntry.getEntryBy());
        paidBill.setPaymentDate(
                DateFormatterUtil.formatToBSWithTime(paymentEntry.getDate()));
        paidBill.setType("NORMAL");
        return paidBill;
    }

    private List<ChargePaymentDTO> buildChargeRows(List<ChargePayment> chargePayments, PaidBillDTO paidBill) {

        List<ChargePaymentDTO> rows = new ArrayList<>();
        Map<ChargeDisplayType, BigDecimal> aggregation = new LinkedHashMap<>();
        BigDecimal totalTaxable = BigDecimal.ZERO;
        BigDecimal totalVat = BigDecimal.ZERO;
        BigDecimal totalVatExempt = BigDecimal.ZERO;

        for (ChargePayment cp : chargePayments) {

            Charge charge = cp.getCharge();
            ChargeDisplayType type = resolveDisplayType(charge);
            VatService.PaymentTaxBreakdown taxBreakdown = vatService.paymentTaxBreakdownOf(charge, cp.getAmount());
            totalTaxable = totalTaxable.add(taxBreakdown.taxableAmount());
            totalVat = totalVat.add(taxBreakdown.vatAmount());
            if (taxBreakdown.vatAmount().compareTo(BigDecimal.ZERO) > 0) {
                totalVatExempt = totalVatExempt.add(taxBreakdown.vatExemptAmount());
            }

            boolean shouldAggregate = type == ChargeDisplayType.SANRACHANA ||
                    type == ChargeDisplayType.BIMA ||
                    type == ChargeDisplayType.METER_READING_PENALTY ||
                    type == ChargeDisplayType.SANRACHANA_PENALTY;

            if (shouldAggregate) {
                aggregation.merge(type, cp.getAmount(), BigDecimal::add);
                continue;
            }

            // ❌ NOT aggregated → per charge row
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(charge.getId());
            applyTaxBreakdown(dto, cp.getAmount(), taxBreakdown);

            if (charge instanceof MeterReadingCharge mc) {
                dto.setChargeDescription(
                        "विद्युत महसुल : " + mc.getMonth() + "/" + mc.getYear() + " [" + mc.getConsumptionUnits()
                                + " युनिट]");
            } else if (charge instanceof AdministrativeCharge ac) {
                dto.setChargeDescription(ac.getDescription());
            } else {
                dto.setChargeDescription("अन्य शुल्क");
            }

            rows.add(dto);
        }

        // ✅ aggregated rows (sanrachana, bima, penalties)
        aggregation.forEach((type, amount) -> {
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(null);
            dto.setChargeDescription(displayLabel(type));
            applyTaxBreakdown(dto, amount,
                    new VatService.PaymentTaxBreakdown(BigDecimal.ZERO, BigDecimal.ZERO, amount, null));
            rows.add(dto);
        });

        setTaxSummary(paidBill, totalTaxable, totalVat, totalVatExempt);

        return rows;
    }

    private void applyTaxBreakdown(ChargePaymentDTO dto, BigDecimal amountPaid,
            VatService.PaymentTaxBreakdown taxBreakdown) {
        BigDecimal displayedAmount = toMoney(amountPaid);
        BigDecimal taxableAmount = toMoney(taxBreakdown.taxableAmount());
        BigDecimal vatAmount = toMoney(taxBreakdown.vatAmount());

        dto.setAmountPaid(displayedAmount);
        dto.setTaxableAmount(taxableAmount);
        dto.setVatAmount(vatAmount);
        dto.setVatExemptAmount(displayedAmount.subtract(taxableAmount).subtract(vatAmount));
        if (vatAmount.compareTo(BigDecimal.ZERO) > 0) {
            dto.setVatPercent(taxBreakdown.vatPercent());
        }
    }

    private void setTaxSummary(PaidBillDTO paidBill, BigDecimal totalTaxable, BigDecimal totalVat,
            BigDecimal totalVatExempt) {
        BigDecimal taxableAmount = toMoney(totalTaxable);
        BigDecimal vatAmount = toMoney(totalVat);
        BigDecimal vatExemptAmount = toMoney(totalVatExempt);

        paidBill.setTotalTaxableAmount(taxableAmount);
        paidBill.setTotalVatAmount(vatAmount);
        paidBill.setTotalVatExemptAmount(vatExemptAmount);
        paidBill.setType(vatAmount.compareTo(BigDecimal.ZERO) > 0 ? "VAT" : "NORMAL");
    }

    private BigDecimal toMoney(BigDecimal amount) {
        return (amount == null ? BigDecimal.ZERO : amount).setScale(2, RoundingMode.HALF_UP);
    }

    // ====================================================================
    // ================== 🔥 MODIFIED METHODS END ==========================
    // ====================================================================
    private ChargeDisplayType resolveDisplayType(Charge charge) {

        if (charge instanceof PenaltyCharge pc) {
            Charge source = pc.getSourceCharge();

            if (source instanceof MeterReadingCharge) {
                return ChargeDisplayType.METER_READING_PENALTY;
            }

            if (source instanceof AdministrativeCharge ac) {
                String desc = ac.getDescription().toLowerCase();
                if (desc.contains("sanrachana")) {
                    return ChargeDisplayType.SANRACHANA_PENALTY;
                }
            }
            return ChargeDisplayType.OTHER;
        }

        if (charge instanceof MeterReadingCharge) {
            return ChargeDisplayType.METER_READING;
        }

        if (charge instanceof AdministrativeCharge ac) {
            String desc = ac.getDescription().toLowerCase();
            if (desc.contains("sanrachana")) {
                return ChargeDisplayType.SANRACHANA;
            }
            if (desc.contains("bima")) {
                return ChargeDisplayType.BIMA;
            }
        }

        return ChargeDisplayType.OTHER;
    }

    private String displayLabel(ChargeDisplayType type) {
        return switch (type) {
            case SANRACHANA -> "संरचना (समष्टि)";
            case SANRACHANA_PENALTY -> "जरिवाना : संरचना";
            case BIMA -> "बीमा (समष्टि)";
            case METER_READING -> "विद्युत महसुल (एकत्रित)";
            case METER_READING_PENALTY -> "जरिवाना : विद्युत महसुल";
            default -> "अन्य शुल्क";
        };
    }

}

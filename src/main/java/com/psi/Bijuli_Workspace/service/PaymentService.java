package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePayment;
import com.psi.Bijuli_Workspace.dto.TransactionDTO;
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
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
import com.psi.Bijuli_Workspace.utils.NepalPayReportUtil;
import com.psi.Bijuli_Workspace.utils.NumberGenerator;

@Service
public class PaymentService {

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
    private CustomerQRRepository customerQRRepository;

    @Autowired
    private NepalPayConfigurationProperties nepalPayConfig;

    @Autowired
    private RestClient restClient;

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
        Customer customer = customerRepository.findById(customerId)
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

            BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;

            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);

            if (charge instanceof MeterReadingCharge mrc) {
                BigDecimal penalty = ledgerUtils.determinePenaltyOnAmount(mrc, amountToPay);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    PenaltyCharge penaltyCharge = createPenaltyCharge(customerId, penalty, mrc, receiptNumber);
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

            if (charge.isFullyPaid()) {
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

            BigDecimal unpaidAmount = penaltyCharge.getAmount().subtract(penaltyCharge.getTotalPaid());
            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);

            ChargePayment cp = new ChargePayment();
            cp.setCharge(penaltyCharge);
            cp.setAmount(amountToPay);
            cp.setPaidDate(LocalDateTime.now());
            cp.setReceiptNumber(receiptNumber);
            penaltyCharge.addPayment(cp);

            if (penaltyCharge.isFullyPaid()) {
                penaltyCharge.setPaid(true);
                penaltyCharge.setPaidDate(LocalDateTime.now());
            }

            remainingPayment = remainingPayment.subtract(amountToPay);
            paymentRemarks.append("Paid Penalty Charge #").append(penaltyCharge.getId()).append(" (")
                    .append(amountToPay).append("), ");
        }

        // Set final balance just once with full penalty accounted
        paymentEntry.setBalance(currentBalance.subtract(paymentAmount).add(totalPenalty));
        paymentEntry.setDate(LocalDateTime.now().plusSeconds(2));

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
            if (charge instanceof MeterReadingCharge) {
                BigDecimal penalty = ledgerUtils.determinePenalty(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    penaltyAmount = penaltyAmount.add(penalty);
                    System.out.println("Penalty amount for charge #" + charge.getId() + ": " + penalty);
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
                            description = "Penalty Charge : " + pc.getMeterReadingCharge().getMonth() + "/"
                                    + pc.getMeterReadingCharge().getYear() + " ["
                                    + pc.getMeterReadingCharge().getConsumptionUnits() + " units]";
                            reference = pc.getReceiptNumber().getName();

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
     * for a customer.
     */
    public PaymentDetailsForOnlinePayment getPaymentDetailsForOnlinePayment(Long searchId, String tenant)
            throws JsonProcessingException {

        Optional<Customer> customerOpt = customerRepository.findByCustomerNoNumeric(searchId);

        Customer customer = customerOpt
                .orElseThrow(() -> new RuntimeException("Customer not found with customer number: " + searchId));

        Long customerId = customer.getId();

        List<CustomerQR> listofcustomerqr = customerQRRepository
                .findByCustomerIdAndStatus(customerId, CustomerQR.QRStatus.UNPAID);

        if (listofcustomerqr == null) {
            listofcustomerqr = Collections.emptyList();
        }

        for (CustomerQR customerQR : listofcustomerqr) {
            NepalPayReportUtil.getSingleTransactionReport(customerQR.getValidationTraceId(), tenant, restClient,
                    nepalPayConfig, customerQRRepository, this);
        }

        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        List<PaymentDetailsForOnlinePayment.ChargeDetail> chargeDetails = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Charge charge : unpaidCharges) {
            BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;

            String description = "Charge #" + charge.getId();
            BigDecimal amount = unpaidAmount;

            if (charge instanceof MeterReadingCharge) {
                MeterReadingCharge mrc = (MeterReadingCharge) charge;
                description = "Electricity Charge " + mrc.getMonth() + "/" + mrc.getYear() +
                        " [" + mrc.getConsumptionUnits() + " units]";

                BigDecimal dynamicPenalty = ledgerUtils.determinePenalty(charge);
                if (dynamicPenalty.compareTo(BigDecimal.ZERO) > 0) {
                    // Add penalty as a separate line
                    PaymentDetailsForOnlinePayment.ChargeDetail penaltyDetail = new PaymentDetailsForOnlinePayment.ChargeDetail();
                    penaltyDetail.setId("Penalty-" + charge.getId());
                    penaltyDetail.setDescription("Penalty for " + mrc.getMonth() + "/" + mrc.getYear());
                    penaltyDetail.setAmount(dynamicPenalty.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    chargeDetails.add(penaltyDetail);
                    totalAmount = totalAmount.add(dynamicPenalty);
                }
            } else if (charge instanceof AdministrativeCharge adminCharge) {
                description = "Administrative Charge: " + adminCharge.getDescription();
            } else if (charge instanceof PenaltyCharge pc) {
                PenaltyCharge penaltyCharge = (PenaltyCharge) charge;
                description = "Penalty Charge for " + penaltyCharge.getMeterReadingCharge().getMonth() + "/"
                        + penaltyCharge.getMeterReadingCharge().getYear();
            }

            PaymentDetailsForOnlinePayment.ChargeDetail detail = new PaymentDetailsForOnlinePayment.ChargeDetail();
            detail.setId(String.valueOf(charge.getId()));
            detail.setDescription(description);
            detail.setAmount(amount.setScale(2, RoundingMode.HALF_UP).doubleValue());
            chargeDetails.add(detail);

            totalAmount = totalAmount.add(amount);
        }

        PaymentDetailsForOnlinePayment result = new PaymentDetailsForOnlinePayment();
        result.setCustomerName(customer.getCustomersNameEnglish());
        result.setAddress(customer.getAddressEnglish());
        result.setMeterSerialNumber(customer.getMeterSerial());
        result.setCustomerType(customer.getCustomerType().getCustomerTypeName());
        result.setBillAmount(totalAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
        result.setCharges(chargeDetails);

        return result;
    }

    public PaidBillDTO getPaidBillByReceiptName(String receiptNumber) {

        // Fetch receipt by name
        ReceiptNumber receiptNumberObj = receiptNumberRepository.findByName(receiptNumber);
        if (receiptNumberObj == null) {
            throw new RuntimeException("Receipt number not found: " + receiptNumber);
        }

        // Fetch original payment ledger entry
        LedgerEntry paymentEntry = ledgerEntryRepository
                .findByReceiptNumberAndCreditGreaterThan(receiptNumberObj, BigDecimal.ZERO)
                .orElseThrow(() -> new RuntimeException(
                        "Original payment entry not found for receipt number: " + receiptNumber));

        // Extract customer from payment entry
        Customer customer = paymentEntry.getCustomer();
        if (customer == null) {
            throw new RuntimeException("Customer not associated with this receipt: " + receiptNumber);
        }

        Long customerId = customer.getId();

        // Fetch all charge payments for this receipt
        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);

        // Build PaidBillDTO (same as getPaidBillByReceiptId)
        PaidBillDTO paidBill = new PaidBillDTO();
        paidBill.setReceiptNumber(receiptNumberObj.getName());
        paidBill.setTotalAmount(paymentEntry.getCredit());
        paidBill.setCustomerId(customerId);
        paidBill.setBalanceAfterPayment(paymentEntry.getBalance());
        paidBill.setCustomerName(customer.getCustomersNameEnglish());
        paidBill.setCustomerNo(customer.getCustomerNo());
        paidBill.setMobileNumber(customer.getMobileNumber());
        paidBill.setAddress(customer.getAddressEnglish());
        paidBill.setReceivedBy(paymentEntry.getEntryBy());
        paidBill.setPaymentDate(DateFormatterUtil.formatToBSWithTime(paymentEntry.getDate()));

        // Charge payments list (same as your optimized version)
        List<ChargePaymentDTO> chargePaymentDTOs = chargePayments.stream()
                .map(cp -> {
                    ChargePaymentDTO dto = new ChargePaymentDTO();
                    dto.setChargeId(cp.getCharge().getId());
                    dto.setAmountPaid(cp.getAmount());

                    String description = switch (cp.getCharge()) {
                        case MeterReadingCharge mrc -> "विद्युत महसुल : " + mrc.getMonth() + "/" + mrc.getYear()
                                + " [" + mrc.getConsumptionUnits() + " Unit]";
                        case AdministrativeCharge ac -> ac.getDescription();
                        case PenaltyCharge pc -> "जरिवाना :";
                        default -> "अज्ञात शुल्क प्रकार";
                    };

                    dto.setChargeDescription(description);
                    return dto;
                })
                .collect(Collectors.toList());

        paidBill.setChargePayments(chargePaymentDTOs);

        return paidBill;
    }

    // New optimized method returning PaidBillDTO
    public PaidBillDTO getPaidBillByReceiptId(Long receiptId, Long customerId) {
        // Fetch receipt and validate
        ReceiptNumber receiptNumberObj = receiptNumberRepository.findById(receiptId)
                .orElseThrow(() -> new RuntimeException("Receipt ID not found: " + receiptId));

        // Fetch customer and validate
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        // Fetch ledger entry with customer validation
        LedgerEntry paymentEntry = ledgerEntryRepository
                .findByReceiptNumberAndCreditGreaterThan(receiptNumberObj, BigDecimal.ZERO)
                .orElseThrow(
                        () -> new RuntimeException("Original payment entry not found for receipt ID: " + receiptId +
                                " and customer ID: " + customerId));

        // Fetch charge payments in bulk
        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);

        // Create PaidBillDTO
        PaidBillDTO paidBill = new PaidBillDTO();
        paidBill.setReceiptNumber(receiptNumberObj.getName());
        paidBill.setTotalAmount(paymentEntry.getCredit());
        paidBill.setCustomerId(customerId);
        paidBill.setBalanceAfterPayment(paymentEntry.getBalance());
        paidBill.setCustomerName(customer.getCustomersNameEnglish());
        paidBill.setCustomerNo(customer.getCustomerNo());
        paidBill.setMobileNumber(customer.getMobileNumber());
        paidBill.setAddress(customer.getAddressEnglish());
        paidBill.setReceivedBy(paymentEntry.getEntryBy());

        paidBill.setPaymentDate(DateFormatterUtil.formatToBSWithTime(paymentEntry.getDate()));

        // Optimize charge payment DTO creation
        List<ChargePaymentDTO> chargePaymentDTOs = chargePayments.stream()
                .map(cp -> {
                    ChargePaymentDTO dto = new ChargePaymentDTO();
                    dto.setChargeId(cp.getCharge().getId());
                    dto.setAmountPaid(cp.getAmount());

                    String description = switch (cp.getCharge()) {
                        case MeterReadingCharge mrc -> "विद्युत महसुल : " + mrc.getMonth() + "/" + mrc.getYear()
                                + " [" + mrc.getConsumptionUnits() + " Unit]";
                        case AdministrativeCharge ac -> ac.getDescription(); // Could also be in Nepali
                        case PenaltyCharge pc -> "जरिवाना :";
                        default -> "अज्ञात शुल्क प्रकार";
                    };
                    dto.setChargeDescription(description);

                    return dto;
                })
                .collect(Collectors.toList());
        paidBill.setChargePayments(chargePaymentDTOs);

        return paidBill;
    }

    private PenaltyCharge createPenaltyCharge(Long customerId, BigDecimal penalty,
            MeterReadingCharge meterReadingCharge, ReceiptNumber receiptNumber) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
        System.out.println("Penalty charge created for customer: " + customer.getCustomersNameEnglish()
                + " with penalty: " + penalty);
        PenaltyCharge penaltyCharge = new PenaltyCharge();
        penaltyCharge.setCustomer(customer);
        penaltyCharge.setAmount(penalty);
        penaltyCharge.setReceiptNumber(receiptNumber);
        penaltyCharge.setMeterReadingCharge(meterReadingCharge);

        chargeRepository.save(penaltyCharge);
        ledgerUtils.addChargeToLedger(penaltyCharge, "System");
        return penaltyCharge;
    }

}

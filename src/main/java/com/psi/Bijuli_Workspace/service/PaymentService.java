package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.BillDTO;
import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailDTO;
import com.psi.Bijuli_Workspace.dto.TransactionDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.model.ReceiptNumber;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.ReceiptNumberRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import com.psi.Bijuli_Workspace.utils.DateFormatterUtil;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;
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
    private NumberGenerator receiptGenerator;

    @Transactional
    public PaidBillDTO processPayment(Long customerId, BigDecimal paymentAmount, String paidBy, String paymentMethod) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);
        ReceiptNumber receiptNumber = receiptGenerator.generateReceiptNumber(paymentMethod);

        LedgerEntry paymentEntry = new LedgerEntry();
        paymentEntry.setCustomer(customer);
        paymentEntry.setDebit(BigDecimal.ZERO);
        paymentEntry.setCredit(paymentAmount);
        paymentEntry.setBalance(currentBalance.subtract(paymentAmount));
        paymentEntry.setEntryBy(paidBy);
        paymentEntry.setReceiptNumber(receiptNumber);
        StringBuilder paymentRemarks = new StringBuilder();

        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);
        BigDecimal remainingPayment = paymentAmount;
        List<Charge> newlyCreatedPenalties = new ArrayList<>();

        for (Charge charge : unpaidCharges) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0)
                break;
            BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;
            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);

            if (charge instanceof MeterReadingCharge) {
                BigDecimal penalty = ledgerUtils.determinePenaltyOnAmount(charge, amountToPay);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    PenaltyCharge penaltyCharge = createPenaltyCharge(customerId, penalty, (MeterReadingCharge) charge,
                            receiptNumber);
                    newlyCreatedPenalties.add(penaltyCharge);
                    paymentEntry.setBalance(currentBalance.subtract(paymentAmount).add(penalty));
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

        paymentEntry.setDate(LocalDateTime.now().plusSeconds(2));

        ledgerEntryRepository.save(paymentEntry);
        chargeRepository.saveAll(unpaidCharges);
        chargeRepository.saveAll(newlyCreatedPenalties);

        if (remainingPayment.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Remaining amount " + remainingPayment + " recorded as advance payment");
        }
        return getPaidBillByReceiptId(receiptNumber.getId(), customerId);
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
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        // Get current balance (due amount)
        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);

        // Calculate total penalty amount (dynamically) like in above processPayment
        // method
        // Calculate total penalty amount dynamically
        BigDecimal penaltyAmount = BigDecimal.ZERO;
        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        for (Charge charge : unpaidCharges) {
            if (charge instanceof MeterReadingCharge) {

                BigDecimal penalty = ledgerUtils.determinePenalty(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    penaltyAmount = penaltyAmount.add(penalty);
                }
            }
        }

        // Get the latest transactions for the customer
        List<TransactionDTO> recentTransactions = ledgerEntryRepository.getTop3Transaction(customerId)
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
                            // Optionally add: reference += " [" + DateFormatterUtil.formatToBSWithTime(receipt.getCancelledDate()) + "]";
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

        // Create and return the DTO
        PaymentDetailDTO paymentDetail = new PaymentDetailDTO();
        BigDecimal dueAmount = currentBalance.add(penaltyAmount).setScale(0, RoundingMode.HALF_UP);
        paymentDetail.setDueAmount(dueAmount);
        paymentDetail.setPenaltyAmount(penaltyAmount);
        paymentDetail.setRecentTransactions(recentTransactions);

        return paymentDetail;
    }

    public BillDTO getBillByReceiptNumber(String receiptNumber) {
        ReceiptNumber receiptNumberObj = receiptNumberRepository.findByName(receiptNumber);
        if (receiptNumberObj == null) {
            throw new RuntimeException("Receipt number not found: " + receiptNumber);
        }
        LedgerEntry paymentEntry = ledgerEntryRepository.findByReceiptNumber(receiptNumberObj)
                .orElseThrow(() -> new RuntimeException("Receipt number not found: " + receiptNumber));

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumberObj);

        BillDTO bill = new BillDTO();
        bill.setReceiptNumber(receiptNumber);
        bill.setPaymentDate(paymentEntry.getDate());
        bill.setTotalAmount(paymentEntry.getCredit());
        bill.setCustomerId(paymentEntry.getCustomer().getId());

        List<ChargePaymentDTO> chargePaymentDTOs = chargePayments.stream().map(cp -> {
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(cp.getCharge().getId());
            // if cp.getCharge is instance of administrative charge than set description
            // from administrative charge
            // otherwise set description from meter reading charge from month and year of
            // charge
            if (cp.getCharge() instanceof MeterReadingCharge) {
                MeterReadingCharge meterReadingCharge = (MeterReadingCharge) cp.getCharge();
                dto.setChargeDescription("Electricity Charge : " + meterReadingCharge.getMonth() + "/"
                        + meterReadingCharge.getYear() + " [" + meterReadingCharge.getConsumptionUnits() + " units]");
            } else if (cp.getCharge() instanceof AdministrativeCharge) {
                dto.setChargeDescription(((AdministrativeCharge) cp.getCharge()).getDescription());
            } else if (cp.getCharge() instanceof PenaltyCharge) {
                dto.setChargeDescription("Penalty Charge");
            } else {
                dto.setChargeDescription("Unknown Charge Type");
            }
            dto.setAmountPaid(cp.getAmount());
            return dto;
        }).collect(Collectors.toList());

        bill.setChargePayments(chargePaymentDTOs);
        bill.setBalanceAfterPayment(paymentEntry.getBalance());

        return bill;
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
        LedgerEntry paymentEntry = ledgerEntryRepository.findByReceiptNumberAndCreditGreaterThan(receiptNumberObj, BigDecimal.ZERO)
        .orElseThrow(() -> new RuntimeException("Original payment entry not found for receipt ID: " + receiptId +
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

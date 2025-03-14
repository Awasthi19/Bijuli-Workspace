package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.BillDTO;
import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;


@Service
public class ChargeService {

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private MeterReadingChargeRepository meterReadingChargeRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;


    @Transactional
    public void createMeterReadingCharge(MeterReadingChargeDTO dto) {
        // Fetch the customer
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));

        // Fetch the last meter reading charge for this customer to get the previous reading
        MeterReadingCharge lastCharge = meterReadingChargeRepository.findTopByCustomerOrderByIdDesc(customer);
        BigDecimal previousReading = (lastCharge != null) ? lastCharge.getCurrentReading() : BigDecimal.ZERO;

        // Get the current reading from the DTO
        BigDecimal currentReading = dto.getCurrentReading();

        // Calculate consumption units
        BigDecimal consumptionUnits = currentReading.subtract(previousReading);

        // Calculate amount (consumptionUnits * rate)
        BigDecimal amount = consumptionUnits.multiply(BigDecimal.valueOf(10));

        // Create the MeterReadingCharge entity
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
        // verifiedDate and meterStatus are left null initially

        // Save the charge
        chargeRepository.save(charge);

        // Add to ledger
        addChargeToLedger(charge);
    }

    @Transactional
    public Long createAdministrativeCharge(AdministrativeChargeDTO dto) {
        // Fetch the customer
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + dto.getCustomerId()));
    
        // Create the AdministrativeCharge entity
        AdministrativeCharge charge = new AdministrativeCharge();
        charge.setCustomer(customer);
        charge.setDescription(dto.getDescription());
        charge.setAmount(dto.getAmount());
    
        // Save the charge and get the generated ID
        charge = chargeRepository.save(charge);
    
        // Add to ledger
        addChargeToLedger(charge);
    
        // Return the generated charge ID
        return charge.getId();
    }
    

    private void addChargeToLedger(Charge charge) {
        BigDecimal currentBalance = calculateCustomerBalance(charge.getCustomer());
        BigDecimal chargeAmount = charge.getAmount();
        BigDecimal debitAmount = chargeAmount; // Always full charge amount
        BigDecimal creditAmount = BigDecimal.ZERO;
    
        // Check if there's an advance payment (negative balance)
        if (currentBalance.compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal advancePayment = currentBalance.abs(); // Absolute value of negative balance
            BigDecimal amountPaidInternally = advancePayment.min(chargeAmount); // Use advance up to charge amount
    
            if (amountPaidInternally.compareTo(BigDecimal.ZERO) > 0) {
                // Create an internal payment without a receipt number
                ChargePayment internalPayment = new ChargePayment();
                internalPayment.setCharge(charge);
                internalPayment.setAmount(amountPaidInternally);
                internalPayment.setPaidDate(LocalDateTime.now());
                internalPayment.setReceiptNumber(null); // No receipt number for internal adjustment
                charge.addPayment(internalPayment);
    
                // Record the internal payment as a credit in the ledger
                creditAmount = amountPaidInternally;
    
                // If the charge is fully paid by the advance
                if (charge.isFullyPaid()) {
                    charge.setPaid(true);
                    charge.setPaidDate(LocalDateTime.now());
                }
    
                // Save the charge with the internal payment
                chargeRepository.save(charge);
            }
        }
    
        // Create the ledger entry
        LedgerEntry ledgerEntry = new LedgerEntry();
        ledgerEntry.setCustomer(charge.getCustomer());
        ledgerEntry.setDate(LocalDateTime.now());
        ledgerEntry.setDescription(charge.getDescription());
        ledgerEntry.setDebit(debitAmount);
        ledgerEntry.setCredit(creditAmount);
        if (currentBalance.compareTo(BigDecimal.ZERO) < 0) {
            ledgerEntry.setBalance(currentBalance.add(debitAmount)); // Negative balance: add debit only
        } else {
            ledgerEntry.setBalance(currentBalance.add(debitAmount).subtract(creditAmount)); // Positive balance: add debit, subtract credit
        }
        ledgerEntry.setEntryBy("SYSTEM");
    
        // Add remarks if part of the charge was paid internally
        if (creditAmount.compareTo(BigDecimal.ZERO) > 0) {
            ledgerEntry.setRemarks("Adjusted with advance payment of " + creditAmount);
        }
    
        ledgerEntryRepository.save(ledgerEntry);
    }

    private BigDecimal determinePenalty(Charge charge) {
        BigDecimal penalty = BigDecimal.ZERO;
        LocalDateTime currentDate = LocalDateTime.now();
    
        if (charge instanceof MeterReadingCharge) {
            MeterReadingCharge meterCharge = (MeterReadingCharge) charge;
            
            // Get the most recent payment date for this charge
            LocalDateTime lastPaymentDate = null;
            List<ChargePayment> payments = charge.getPayments();
            if (payments != null && !payments.isEmpty()) {
                lastPaymentDate = payments.stream()
                    .map(ChargePayment::getPaidDate)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
            }
    
            // If there are no payments, use the upload date as fallback
            if (lastPaymentDate == null) {
                lastPaymentDate = meterCharge.getUploadDate();
            }
            
            if (lastPaymentDate != null) {
                long minutesLate = ChronoUnit.MINUTES.between(lastPaymentDate, currentDate);
                if (minutesLate >= 2) {  // You might want to adjust this threshold
                    BigDecimal totalPaid = charge.getTotalPaid() != null ? charge.getTotalPaid() : BigDecimal.ZERO;
                    BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);
                    if (unpaidAmount.compareTo(BigDecimal.ZERO) > 0) {
                        penalty = unpaidAmount.multiply(BigDecimal.valueOf(0.10)); // 10% of unpaid amount
                    }
                }
            }
        }
        return penalty;
    }

    @Transactional
    public void processPayment(Long customerId, BigDecimal paymentAmount, String paidBy) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
    
        BigDecimal currentBalance = calculateCustomerBalance(customer);
    
        // Generate a receipt number for this payment transaction
        String receiptNumber = generateReceiptNumber();
    
        // Create LedgerEntry for the payment
        LedgerEntry paymentEntry = new LedgerEntry();
        paymentEntry.setCustomer(customer);
        paymentEntry.setDescription("Customer Payment");
        paymentEntry.setDebit(BigDecimal.ZERO);
        paymentEntry.setCredit(paymentAmount);
        paymentEntry.setBalance(currentBalance.subtract(paymentAmount));
        paymentEntry.setEntryBy(paidBy);
        paymentEntry.setReceiptNumber(receiptNumber);
        StringBuilder paymentRemarks = new StringBuilder();
    
        List<Charge> unpaidCharges = chargeRepository.findByCustomerIdAndPaidFalseOrderByIdAsc(customerId);
        BigDecimal remainingPayment = paymentAmount;
    
        // List to hold newly created penalties to be processed
        List<Charge> newlyCreatedPenalties = new ArrayList<>();
    
        for (Charge charge : unpaidCharges) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
    
            if (charge instanceof MeterReadingCharge) {
                BigDecimal penalty = determinePenalty(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    // Create a new AdministrativeCharge for the penalty
                    AdministrativeChargeDTO penaltyDTO = new AdministrativeChargeDTO();
                    penaltyDTO.setCustomerId(customerId);
                    penaltyDTO.setAmount(penalty);
                    penaltyDTO.setDescription("Penalty for late payment of Charge #" + charge.getId());
    
                    Long penaltyChargeId = createAdministrativeCharge(penaltyDTO);

                    // Retrieve the newly created penalty charge and add it to the list
                    Charge newPenaltyCharge = chargeRepository.findById(penaltyChargeId)
                            .orElseThrow(() -> new RuntimeException("Penalty charge not found with ID: " + penaltyChargeId));
                    newlyCreatedPenalties.add(newPenaltyCharge);
    
                    // Update balance after penalty
                    paymentEntry.setBalance(currentBalance.subtract(paymentAmount).add(penalty));
                }
            }
    
            BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
    
            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);
    
            // Create a ChargePayment entry for this allocation
            ChargePayment cp = new ChargePayment();
            cp.setCharge(charge);
            cp.setAmount(amountToPay);
            cp.setPaidDate(LocalDateTime.now());
            cp.setReceiptNumber(receiptNumber);
            charge.addPayment(cp);
    
            // Check if this payment makes the charge fully paid
            if (charge.isFullyPaid()) {
                charge.setPaid(true);
                charge.setPaidDate(LocalDateTime.now());
            }
    
            remainingPayment = remainingPayment.subtract(amountToPay);
            paymentRemarks.append("Paid Charge #")
                          .append(charge.getId())
                          .append(" (")
                          .append(amountToPay)
                          .append("), ");
        }
    
        // Process newly created penalties in the same payment cycle
        for (Charge penaltyCharge : newlyCreatedPenalties) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
    
            BigDecimal unpaidAmount = penaltyCharge.getAmount().subtract(penaltyCharge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
    
            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);
    
            // Create a ChargePayment entry for penalty payment
            ChargePayment cp = new ChargePayment();
            cp.setCharge(penaltyCharge);
            cp.setAmount(amountToPay);
            cp.setPaidDate(LocalDateTime.now());
            cp.setReceiptNumber(receiptNumber);
            penaltyCharge.addPayment(cp);
    
            // Check if this payment makes the penalty charge fully paid
            if (penaltyCharge.isFullyPaid()) {
                penaltyCharge.setPaid(true);
                penaltyCharge.setPaidDate(LocalDateTime.now());
            }
    
            remainingPayment = remainingPayment.subtract(amountToPay);
            paymentRemarks.append("Paid Penalty Charge #")
                          .append(penaltyCharge.getId())
                          .append(" (")
                          .append(amountToPay)
                          .append("), ");
        }
    
        // Set remarks for the LedgerEntry
        String remarks = paymentRemarks.length() > 0
                ? paymentRemarks.substring(0, paymentRemarks.length() - 2)
                : "Advance Payment";
        paymentEntry.setRemarks(remarks);
    
        // Save the LedgerEntry and charges (cascades to ChargePayment due to CascadeType.ALL)
        paymentEntry.setDate(LocalDateTime.now());
        ledgerEntryRepository.save(paymentEntry);
        chargeRepository.saveAll(unpaidCharges);
        chargeRepository.saveAll(newlyCreatedPenalties);
    
        if (remainingPayment.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Remaining amount " + remainingPayment + " recorded as advance payment");
        }
    }
    
    private BigDecimal calculateCustomerBalance(Customer customer) {
        List<LedgerEntry> entries = ledgerEntryRepository.findByCustomerIdOrderByDateDesc(customer.getId());
        return entries.isEmpty() ? BigDecimal.ZERO : entries.get(0).getBalance();
    }

    private String generateReceiptNumber() {
        return "REC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public BillDTO getBillByReceiptNumber(String receiptNumber) {
        LedgerEntry paymentEntry = ledgerEntryRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new RuntimeException("Receipt number not found: " + receiptNumber));

        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumber);

        BillDTO bill = new BillDTO();
        bill.setReceiptNumber(receiptNumber);
        bill.setPaymentDate(paymentEntry.getDate());
        bill.setTotalAmount(paymentEntry.getCredit());
        bill.setCustomerId(paymentEntry.getCustomer().getId());

        List<ChargePaymentDTO> chargePaymentDTOs = chargePayments.stream().map(cp -> {
            ChargePaymentDTO dto = new ChargePaymentDTO();
            dto.setChargeId(cp.getCharge().getId());
            dto.setChargeDescription(cp.getCharge().getDescription());
            dto.setAmountPaid(cp.getAmount());
            return dto;
        }).collect(Collectors.toList());

        bill.setChargePayments(chargePaymentDTOs);
        bill.setBalanceAfterPayment(paymentEntry.getBalance());

        return bill;
    }

    @Transactional
    public void cancelCharge(Long chargeId, String cancelledBy) {
        // Fetch the charge that needs to be cancelled
        Charge charge = chargeRepository.findById(chargeId)
                .orElseThrow(() -> new RuntimeException("Charge not found with ID: " + chargeId));
        
        Customer customer = charge.getCustomer();
        BigDecimal chargeAmount = charge.getAmount();
        
        // Get all payments related to this charge before deletion
        List<ChargePayment> payments = new ArrayList<>(charge.getPayments());
        BigDecimal totalPaid = charge.getTotalPaid();
        
        // Create a ledger entry to reverse the charge
        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(customer);
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDescription("Cancelled: " + charge.getDescription());
        reversalEntry.setDebit(BigDecimal.ZERO);
        reversalEntry.setCredit(chargeAmount);
        reversalEntry.setEntryBy(cancelledBy);
        
        // Add details about the payments in the remarks
        StringBuilder remarksBuilder = new StringBuilder("Charge #" + chargeId + " cancelled. ");
        
        if (!payments.isEmpty()) {
            remarksBuilder.append("Related payments: ");
            for (ChargePayment payment : payments) {
                remarksBuilder.append("Receipt #")
                             .append(payment.getReceiptNumber() != null ? payment.getReceiptNumber() : "N/A")
                             .append(" (")
                             .append(payment.getAmount())
                             .append("), ");
            }
            // Remove the trailing comma and space
            if (payments.size() > 0) {
                remarksBuilder.setLength(remarksBuilder.length() - 2);
            }
        }
        
        reversalEntry.setRemarks(remarksBuilder.toString());
        
        // Calculate the new balance
        BigDecimal currentBalance = calculateCustomerBalance(customer);
        reversalEntry.setBalance(currentBalance.subtract(chargeAmount));
        
        // Save the reversal entry
        ledgerEntryRepository.save(reversalEntry);
        
        // Delete the charge (this will also delete related payments due to CascadeType.ALL)
        chargeRepository.delete(charge);
        
        // Log the cancellation
        System.out.println("Charge #" + chargeId + " cancelled by " + cancelledBy + 
                           ". Amount: " + chargeAmount + ", Paid: " + totalPaid);
    }

    @Transactional
    public void refundCharge(Long customerId, BigDecimal refundAmount, String refundedBy) {
        // get the customer balance
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));
        
        BigDecimal customerBalance = calculateCustomerBalance(customer);

        if (customerBalance.compareTo(BigDecimal.ZERO) < 0) {
            // check if the refund amount is greater than the balance

            if (refundAmount.compareTo(customerBalance.abs()) > 0) {
                throw new RuntimeException("Refund amount is greater than the balance");
            }

            // create a ledger entry for refund
            LedgerEntry refundEntry = new LedgerEntry();
            refundEntry.setCustomer(customer);
            refundEntry.setDate(LocalDateTime.now());
            refundEntry.setDescription("Refund");
            refundEntry.setDebit(refundAmount);
            refundEntry.setCredit(BigDecimal.ZERO);
            refundEntry.setEntryBy(refundedBy);
            refundEntry.setBalance(customerBalance.add(refundAmount));

            // save the ledger entry
            ledgerEntryRepository.save(refundEntry);
        }
        else {
            throw new RuntimeException("Customer has an outstanding balance");
        }
    }


    @Transactional
    public void cancelPayment(String receiptNumber, String cancelledBy) {
        // Step 1: Find the original payment ledger entry
        LedgerEntry originalEntry = ledgerEntryRepository.findByReceiptNumber(receiptNumber)
            .orElseThrow(() -> new RuntimeException("Payment not found with receipt number: " + receiptNumber));

        BigDecimal paymentAmount = originalEntry.getCredit();
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid payment amount for receipt number: " + receiptNumber);
        }

        // Step 2: Find and reverse all charge payments associated with this receipt number
        List<ChargePayment> chargePayments = chargePaymentRepository.findByReceiptNumber(receiptNumber);
        for (ChargePayment cp : chargePayments) {
            Charge charge = cp.getCharge();
            // Remove the payment from the charge's payment list
            charge.getPayments().remove(cp);
            // Update the charge's paid status if it’s no longer fully paid
            if (!charge.isFullyPaid()) {
                charge.setPaid(false);
                charge.setPaidDate(null);
            }
            // Note: orphanRemoval=true on Charge.payments will delete the ChargePayment when the charge is saved
        }

        // Step 3: Calculate the current customer balance
        BigDecimal currentBalance = calculateCustomerBalance(originalEntry.getCustomer());

        // Step 4: Create a reversing ledger entry
        LedgerEntry reversalEntry = new LedgerEntry();
        reversalEntry.setCustomer(originalEntry.getCustomer());
        reversalEntry.setDate(LocalDateTime.now());
        reversalEntry.setDescription("Cancelled Payment: " + originalEntry.getDescription());
        reversalEntry.setDebit(paymentAmount);
        reversalEntry.setCredit(BigDecimal.ZERO);
        reversalEntry.setBalance(currentBalance.add(paymentAmount));
        reversalEntry.setEntryBy(cancelledBy);
        reversalEntry.setRemarks("Cancelled payment with receipt number " + receiptNumber);

        // Step 5: Persist the changes
        ledgerEntryRepository.save(reversalEntry);
        // Charges are managed entities; changes to their payments list will be persisted on transaction commit
    }

}

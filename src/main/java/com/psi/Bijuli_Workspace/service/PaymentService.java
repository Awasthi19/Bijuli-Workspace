package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.BillDTO;
import com.psi.Bijuli_Workspace.dto.ChargePaymentDTO;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.ChargePayment;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.LedgerEntry;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.LedgerEntryRepository;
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
    private LedgerUtils ledgerUtils;

    @Autowired
    private NumberGenerator receiptGenerator;

    @Transactional
    public void processPayment(Long customerId, BigDecimal paymentAmount, String paidBy) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        BigDecimal currentBalance = ledgerUtils.calculateCustomerBalance(customer);
        String receiptNumber = receiptGenerator.generateReceiptNumber();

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
        List<Charge> newlyCreatedPenalties = new ArrayList<>();

        for (Charge charge : unpaidCharges) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) break;

            if (charge instanceof MeterReadingCharge) {
                BigDecimal penalty = ledgerUtils.determinePenalty(charge);
                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    PenaltyCharge penaltyCharge = createPenaltyCharge(customerId, penalty, (MeterReadingCharge) charge,receiptNumber);
                    newlyCreatedPenalties.add(penaltyCharge);
                    paymentEntry.setBalance(currentBalance.subtract(paymentAmount).add(penalty));
                }
            }

            BigDecimal unpaidAmount = charge.getAmount().subtract(charge.getTotalPaid());
            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal amountToPay = unpaidAmount.min(remainingPayment);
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
            paymentRemarks.append("Paid Charge #").append(charge.getId()).append(" (").append(amountToPay).append("), ");
        }

        for (Charge penaltyCharge : newlyCreatedPenalties) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) break;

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
            paymentRemarks.append("Paid Penalty Charge #").append(penaltyCharge.getId()).append(" (").append(amountToPay).append("), ");
        }

        paymentEntry.setRemarks(paymentRemarks.length() > 0 ? paymentRemarks.substring(0, paymentRemarks.length() - 2) : "Advance Payment");
        paymentEntry.setDate(LocalDateTime.now());

        ledgerEntryRepository.save(paymentEntry);
        chargeRepository.saveAll(unpaidCharges);
        chargeRepository.saveAll(newlyCreatedPenalties);

        if (remainingPayment.compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("Remaining amount " + remainingPayment + " recorded as advance payment");
        }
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

    private PenaltyCharge createPenaltyCharge(Long customerId, BigDecimal penalty, MeterReadingCharge meterReadingCharge ,String receiptNumber) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + customerId));

        PenaltyCharge penaltyCharge = new PenaltyCharge();
        penaltyCharge.setCustomer(customer);
        penaltyCharge.setDescription("Penalty for " + meterReadingCharge.getMonth() + "/" + meterReadingCharge.getYear() );
        penaltyCharge.setAmount(penalty);
        penaltyCharge.setReceiptNumber(receiptNumber);
        penaltyCharge.setMeterReadingCharge(meterReadingCharge);

        chargeRepository.save(penaltyCharge);
        ledgerUtils.addChargeToLedger(penaltyCharge);
        return penaltyCharge;
    }
}

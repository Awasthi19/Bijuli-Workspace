package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.BillDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;

@Service
public class ChargeService {

    private final ChargeCreationService chargeCreationService;
    private final PaymentService paymentService;
    private final CancellationService cancellationService;

    @Autowired
    public ChargeService(ChargeCreationService chargeCreationService,
                         PaymentService paymentService,
                         CancellationService cancellationService) {
        this.chargeCreationService = chargeCreationService;
        this.paymentService = paymentService;
        this.cancellationService = cancellationService;
    }

    public void createMeterReadingCharge(MeterReadingChargeDTO dto) {
        chargeCreationService.createMeterReadingCharge(dto);
    }

    public Long createAdministrativeCharge(AdministrativeChargeDTO dto) {
        return chargeCreationService.createAdministrativeCharge(dto);
    }

    public List<Long> createBatchAdministrativeCharges(Long customerId, List<AdministrativeChargeDTO> charges) {
        return chargeCreationService.createBatchAdministrativeCharges(customerId, charges);
    }

    public void processPayment(Long customerId, BigDecimal paymentAmount, String paidBy) {
        paymentService.processPayment(customerId, paymentAmount, paidBy);
    }

    public BillDTO getBillByReceiptNumber(String receiptNumber) {
        return paymentService.getBillByReceiptNumber(receiptNumber);
    }

    public void cancelCharge(Long chargeId, String cancelledBy) {
        cancellationService.cancelCharge(chargeId, cancelledBy);
    }

    public void refundCharge(Long customerId, BigDecimal refundAmount, String refundedBy) {
        cancellationService.refundCharge(customerId, refundAmount, refundedBy);
    }

    public void cancelPayment(String receiptNumber, String cancelledBy) {
        cancellationService.cancelPayment(receiptNumber, cancelledBy);
    }
}

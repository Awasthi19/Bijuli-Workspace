package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingBatchItemResult;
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

    public Long createAdministrativeCharge(AdministrativeChargeDTO dto, String entryBy) {
        return chargeCreationService.createAdministrativeCharge(dto, entryBy);
    }

    public List<Long> createBatchAdministrativeCharges(Long customerId, List<AdministrativeChargeDTO> charges,
            String entryBy) {
        return chargeCreationService.createBatchAdministrativeCharges(customerId, charges, entryBy);
    }

    public String createBatchMeterReadingCharges(List<MeterReadingChargeDTO> charges) {
        return chargeCreationService.createMeterReadingChargeBatch(charges);
    }

    public List<MeterReadingBatchItemResult> createBatchMeterReadingChargesWithResults(List<MeterReadingChargeDTO> charges) {
        return chargeCreationService.createMeterReadingChargeBatchWithResults(charges);
    }

    public void processPayment(Long customerId, BigDecimal paymentAmount, String paidBy, String paymentMethod)
            throws JsonProcessingException {
        paymentService.processPaymentIdempotent(paymentMethod, paymentMethod, customerId, paymentAmount, paidBy,
                paymentMethod);
    }

    public String cancelCharge(Long chargeId, String cancelledBy) {
        return cancellationService.cancelCharge(chargeId, cancelledBy);
    }

    public void cancelPayment(String receiptNumber, String cancelledBy) {
        cancellationService.cancelPayment(receiptNumber, cancelledBy);
    }
}

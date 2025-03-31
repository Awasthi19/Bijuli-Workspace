package com.psi.Bijuli_Workspace.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.AdministrativeChargeDTO;
import com.psi.Bijuli_Workspace.dto.BillDTO;
import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.service.ChargeService;


@RestController
@RequestMapping("/api/charges")
public class ChargeController {

    @Autowired
    private ChargeService chargeService;

    @PostMapping("/administrative")
    public ResponseEntity<String> createAdministrativeCharge(@RequestBody AdministrativeChargeDTO dto) {
        chargeService.createAdministrativeCharge(dto);
        return ResponseEntity.ok("Administrative charge created and ledger updated");
    }

    @PostMapping("/administrative/batch")
    public ResponseEntity<String> createBatchAdministrativeCharges(
            @RequestParam Long customerId,
            @RequestBody List<AdministrativeChargeDTO> charges) {
        List<Long> createdIds = chargeService.createBatchAdministrativeCharges(customerId, charges);
        return ResponseEntity.ok("Created " + createdIds.size() + " administrative charges and updated ledger");
    }

    @PostMapping("/meter-reading")
    public ResponseEntity<String> createMeterReadingCharge(@RequestBody MeterReadingChargeDTO dto) {
        chargeService.createMeterReadingCharge(dto);
        return ResponseEntity.ok("Meter reading charge created and ledger updated");
    }

    @PostMapping("/pay")
    public ResponseEntity<String> processPayment(
            @RequestParam Long customerId,
            @RequestParam BigDecimal amount,
            @RequestParam String paidBy) {
        chargeService.processPayment(customerId, amount, paidBy);
        return ResponseEntity.ok("Payment processed and allocated to charges");
    }

    @GetMapping("/bill")
    public ResponseEntity<BillDTO> getBillByReceiptNumber(@RequestParam String receiptNumber) {
        BillDTO bill = chargeService.getBillByReceiptNumber(receiptNumber);
        return ResponseEntity.ok(bill);
    }

    @PostMapping("/cancel")
    public ResponseEntity<String> cancelCharge(@RequestParam Long chargeId, @RequestParam String cancelledBy) {
        chargeService.cancelCharge(chargeId, cancelledBy);
        return ResponseEntity.ok("Charge cancelled and ledger updated");
    }

    @PostMapping("/refund")
    public ResponseEntity<String> refundCharge(@RequestParam Long customerId, @RequestParam BigDecimal refundAmount, @RequestParam String refundedBy) {
        chargeService.refundCharge(customerId, refundAmount, refundedBy);
        return ResponseEntity.ok("Charge refunded and ledger updated");
    }

    @PostMapping("/cancel-payment")
    public ResponseEntity<String> cancelPayment(@RequestParam String receiptNumber, @RequestParam String cancelledBy) {
        chargeService.cancelPayment(receiptNumber, cancelledBy);
        return ResponseEntity.ok("Payment cancelled and ledger updated");
    }
    
    
}
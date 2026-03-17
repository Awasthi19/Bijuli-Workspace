package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataDTO;
import com.psi.Bijuli_Workspace.service.BranchService;
import com.psi.Bijuli_Workspace.service.ChargeService;
import com.psi.Bijuli_Workspace.service.posService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/pos")
public class posController {

    @Autowired
    private posService psService;

    @Autowired
    private ChargeService chargeService;

    @Autowired
    private BranchService branchService;

    @GetMapping("/download")
    public ResponseEntity<?> getPos() {
        try {
            posDownloadDataDTO posDownloadData = psService.getAllCurrentMonthUnpaidCustomer();
            return ResponseEntity.ok(posDownloadData);
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> createBatchMeterReadingCharges(
            @RequestBody List<MeterReadingChargeDTO> charges) {
        try {
            String res = chargeService.createBatchMeterReadingCharges(charges);
            ActivityLogger.log(null, null, "POS meter reading upload", String.valueOf(charges.size()));
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // ──────────────────────────────────────────────
    // POS Branch Settings endpoints
    // ──────────────────────────────────────────────

    @GetMapping("/settings")
    public ResponseEntity<?> getPosSettings() {
        try {
            return ResponseEntity.ok(branchService.getPosSettings());
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/settings", consumes = "multipart/form-data")
    public ResponseEntity<?> updatePosSettings(
            @RequestParam(value = "footerNote", required = false) String footerNote,
            @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
            @RequestPart(value = "receiptLogo", required = false) MultipartFile receiptLogo) {

        try {
            return ResponseEntity.ok(
                    branchService.updateAllPosSettings(footerNote, phoneNumber, receiptLogo));

        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    private ResponseEntity<?> error(String message, HttpStatus status) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", message);
        return new ResponseEntity<>(errorResponse, status);
    }
}
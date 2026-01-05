package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataDTO;
import com.psi.Bijuli_Workspace.service.ChargeService;
import com.psi.Bijuli_Workspace.service.posService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api")
public class posController {

    @Autowired
    private posService psService;

    @Autowired
    private ChargeService chargeService;

    @GetMapping("/pos/download")
    public ResponseEntity<?> getPos() {
        try {
            posDownloadDataDTO posDownloadData = psService.getAllCurrentMonthUnpaidCustomer();
            return ResponseEntity.ok(posDownloadData);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PostMapping("/pos/upload")
    public ResponseEntity<?> createBatchMeterReadingCharges(
            @RequestBody List<MeterReadingChargeDTO> charges) {
        try {
            String res = chargeService.createBatchMeterReadingCharges(charges);
            ActivityLogger.log(
                    null,
                    null,
                    "POS meter reading upload",
                    String.valueOf(charges.size()));
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

}

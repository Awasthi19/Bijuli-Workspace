package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;
import com.psi.Bijuli_Workspace.dto.posdto.posDownloadDataDTO;
import com.psi.Bijuli_Workspace.service.ChargeService;
import com.psi.Bijuli_Workspace.service.posService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api")
public class posController {

    @Autowired
    private posService psService;

    @Autowired
    private ChargeService chargeService;

    @GetMapping("/pos/{tenantId}")
    public ResponseEntity<?> getPos(@PathVariable String tenantId) {
        try {
            TenantContext.setTenant(tenantId);
            posDownloadDataDTO posDownloadData = psService.getAllCurrentMonthUnpaidCustomer();
            return ResponseEntity.ok(posDownloadData);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/pos/upload/{tenantId}")
    public ResponseEntity<?> createBatchMeterReadingCharges(
            @PathVariable String tenantId,
            @RequestBody List<MeterReadingChargeDTO> charges) {
        try {
            TenantContext.setTenant(tenantId);
            String res = chargeService.createBatchMeterReadingCharges(charges);
            ActivityLogger.log(
                null,
                null,
                "POS meter reading upload",
                String.valueOf(charges.size())
            );
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

}

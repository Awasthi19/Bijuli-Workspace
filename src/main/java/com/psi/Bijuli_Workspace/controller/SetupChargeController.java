package com.psi.Bijuli_Workspace.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.SetupChargeDTO;
import com.psi.Bijuli_Workspace.service.SetupChargeService;

@RestController
@RequestMapping("/api")
public class SetupChargeController {
    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);
    
    @Autowired
    private SetupChargeService setupChargeService;

    @GetMapping("/setup-charges/registration")
    public ResponseEntity<List<SetupChargeDTO>> getSetupCharges() {
        try {
            List<SetupChargeDTO> setupCharges = setupChargeService.getRegistrationSetupCharge();
            if (setupCharges.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            return ResponseEntity.ok(setupCharges);
        } catch (Exception e) {
            logger.error("Error fetching setup charges: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/setup-charges/meter-change")
    public ResponseEntity<List<SetupChargeDTO>> getMeterChangeSetupCharges() {
        try {
            List<SetupChargeDTO> setupCharges = setupChargeService.getMeterChangeSetupCharge();
            if (setupCharges.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            return ResponseEntity.ok(setupCharges);
        } catch (Exception e) {
            logger.error("Error fetching setup charges: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/setup-charges/edit-page")
    public ResponseEntity<List<SetupChargeDTO>> getEditPageCharges() {
        try {
            List<SetupChargeDTO> setupCharges = setupChargeService.getEditPageCharge();
            if (setupCharges.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
            }
            return ResponseEntity.ok(setupCharges);
        } catch (Exception e) {
            logger.error("Error fetching setup charges: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}

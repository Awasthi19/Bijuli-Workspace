package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.model.VerifiedMeterReadingDate;
import com.psi.Bijuli_Workspace.service.VerifiedMeterReadingDateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verified-meter-reading-date")
public class VerifiedMeterReadingDateController {

    private final VerifiedMeterReadingDateService service;

    public VerifiedMeterReadingDateController(
            VerifiedMeterReadingDateService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<VerifiedMeterReadingDate> get() {
        return ResponseEntity.ok(service.get());
    }

    @PostMapping
    public ResponseEntity<VerifiedMeterReadingDate> create(
            @RequestBody VerifiedMeterReadingDate request) {
        return ResponseEntity.ok(service.create(request));
    }

    @PutMapping
    public ResponseEntity<VerifiedMeterReadingDate> update(
            @RequestBody VerifiedMeterReadingDate request) {
        return ResponseEntity.ok(service.update(request));
    }
}

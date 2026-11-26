package com.psi.Bijuli_Workspace.controller;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.model.PrinterSettings;
import com.psi.Bijuli_Workspace.service.PrinterSettingsService;

@RestController
@RequestMapping("/api/printer-settings")
public class PrinterSettingsController {

    private final PrinterSettingsService service;

    public PrinterSettingsController(PrinterSettingsService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PrinterSettings> getSettings() {
        return ResponseEntity.ok(service.getSettings());
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PrinterSettings> saveSettings(@RequestBody PrinterSettings settings) {
        return ResponseEntity.ok(service.saveSettings(settings));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidationError(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
    }
}

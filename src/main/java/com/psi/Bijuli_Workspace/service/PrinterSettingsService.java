package com.psi.Bijuli_Workspace.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.PrinterSettings;
import com.psi.Bijuli_Workspace.model.PrinterSettings.Profile;
import com.psi.Bijuli_Workspace.model.PrinterSettings.Settings;
import com.psi.Bijuli_Workspace.repository.PrinterSettingsRepository;

@Service
public class PrinterSettingsService {

    private static final long SETTINGS_ID = 1L;

    private final PrinterSettingsRepository repository;

    public PrinterSettingsService(PrinterSettingsRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PrinterSettings getSettings() {
        return repository.findById(SETTINGS_ID)
                .map(this::normalize)
                .orElseGet(PrinterSettings::defaults);
    }

    @Transactional
    public PrinterSettings saveSettings(PrinterSettings submitted) {
        PrinterSettings normalized = normalize(submitted);
        normalized.setId(SETTINGS_ID);
        return repository.save(normalized);
    }

    private PrinterSettings normalize(PrinterSettings submitted) {
        if (submitted == null) {
            throw new IllegalArgumentException("Printer settings request body is required");
        }

        List<Profile> submittedProfiles = submitted.getProfiles();
        if (submittedProfiles == null || submittedProfiles.isEmpty()) {
            if (submitted.getActiveProfileId() == null || submitted.getActiveProfileId().isBlank()
                    || "default".equals(submitted.getActiveProfileId())) {
                return PrinterSettings.defaults();
            }
            throw new IllegalArgumentException("profiles must contain the active profile");
        }

        List<Profile> normalizedProfiles = new ArrayList<>();
        Set<String> profileIds = new HashSet<>();
        for (Profile profile : submittedProfiles) {
            if (profile == null || profile.getId() == null || profile.getId().isBlank()) {
                throw new IllegalArgumentException("Each profile must have a non-empty id");
            }
            if (!profileIds.add(profile.getId())) {
                throw new IllegalArgumentException("Profile ids must be unique: " + profile.getId());
            }
            if (profile.getName() == null) {
                throw new IllegalArgumentException("Profile name must not be null: " + profile.getId());
            }
            normalizedProfiles.add(new Profile(
                    profile.getId(),
                    profile.getName(),
                    normalizeSettings(profile.getSettings())));
        }

        String activeProfileId = submitted.getActiveProfileId();
        if (activeProfileId == null || activeProfileId.isBlank()) {
            activeProfileId = normalizedProfiles.get(0).getId();
        }
        if (!profileIds.contains(activeProfileId)) {
            throw new IllegalArgumentException("activeProfileId must match a profile id");
        }

        return new PrinterSettings(activeProfileId, normalizedProfiles);
    }

    private Settings normalizeSettings(Settings submitted) {
        Settings normalized = submitted == null ? Settings.defaults() : submitted;

        String printerName = normalized.getPrinterName() == null ? "" : normalized.getPrinterName();
        String paperSize = defaultValue(normalized.getPaperSize(), "A4");
        String orientation = defaultValue(normalized.getOrientation(), "portrait");
        String colorMode = defaultValue(normalized.getColorMode(), "color");
        String duplexMode = defaultValue(normalized.getDuplexMode(), "simplex");
        Integer copies = normalized.getCopies() == null ? 1 : normalized.getCopies();
        Double customWidthMm = normalized.getCustomWidthMm() == null ? 80D : normalized.getCustomWidthMm();
        Double customHeightMm = normalized.getCustomHeightMm() == null ? 200D : normalized.getCustomHeightMm();
        Boolean printSilent = normalized.getPrintSilent() == null ? true : normalized.getPrintSilent();
        String receiptTemplateId = defaultValue(normalized.getReceiptTemplateId(), "classic");

        requireOneOf("paperSize", paperSize, List.of("A4", "Custom"));
        requireOneOf("orientation", orientation, List.of("portrait", "landscape"));
        requireOneOf("colorMode", colorMode, List.of("color", "grayscale"));
        requireOneOf("duplexMode", duplexMode, List.of("simplex", "shortEdge", "longEdge"));
        requireOneOf("receiptTemplateId", receiptTemplateId, List.of("classic", "a5-compact", "a5-detailed"));

        if (copies < 1 || copies > 99) {
            throw new IllegalArgumentException("copies must be an integer from 1 to 99");
        }
        requirePositiveNumber("customWidthMm", customWidthMm);
        requirePositiveNumber("customHeightMm", customHeightMm);

        return new Settings(printerName, paperSize, customWidthMm, customHeightMm,
                orientation, colorMode, copies, duplexMode, printSilent, receiptTemplateId);
    }

    private static String defaultValue(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }

    private static void requireOneOf(String field, String value, List<String> allowedValues) {
        if (!allowedValues.contains(value)) {
            throw new IllegalArgumentException(field + " must be one of " + allowedValues);
        }
    }

    private static void requirePositiveNumber(String field, Double value) {
        if (value == null || !Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(field + " must be a positive number");
        }
    }
}

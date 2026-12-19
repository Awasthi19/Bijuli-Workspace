package com.psi.Bijuli_Workspace.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * The complete cloud printer-settings document.
 *
 * <p>The nested profile and settings objects intentionally live in this model
 * so the API and persistence represent one document, rather than separate
 * printer/profile/settings resources.</p>
 */
@Entity
@Table(name = "printer_settings")
public class PrinterSettings {

    /** A printer-settings table contains exactly one row per tenant schema. */
    @Id
    @JsonIgnore
    private Long id = 1L;

    @Column(name = "active_profile_id", nullable = false)
    private String activeProfileId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "profiles", columnDefinition = "jsonb", nullable = false)
    private List<Profile> profiles;

    public PrinterSettings() {
    }

    public PrinterSettings(String activeProfileId, List<Profile> profiles) {
        this.activeProfileId = activeProfileId;
        this.profiles = profiles;
    }

    public static PrinterSettings defaults() {
        return new PrinterSettings("default", new ArrayList<>(List.of(Profile.defaults())));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getActiveProfileId() {
        return activeProfileId;
    }

    public void setActiveProfileId(String activeProfileId) {
        this.activeProfileId = activeProfileId;
    }

    public List<Profile> getProfiles() {
        return profiles;
    }

    public void setProfiles(List<Profile> profiles) {
        this.profiles = profiles;
    }

    public static class Profile {
        private String id;
        private String name;
        private Settings settings;

        public Profile() {
        }

        public Profile(String id, String name, Settings settings) {
            this.id = id;
            this.name = name;
            this.settings = settings;
        }

        public static Profile defaults() {
            return new Profile("default", "Default", Settings.defaults());
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Settings getSettings() {
            return settings;
        }

        public void setSettings(Settings settings) {
            this.settings = settings;
        }
    }

    public static class Settings {
        private String printerName;
        private String paperSize;
        private Double customWidthMm;
        private Double customHeightMm;
        private String orientation;
        private String colorMode;
        private Integer copies;
        private String duplexMode;
        private Boolean printSilent;
        private String receiptTemplateId;

        public Settings() {
        }

        public Settings(String printerName, String paperSize, Double customWidthMm,
                Double customHeightMm, String orientation, String colorMode,
                Integer copies, String duplexMode, Boolean printSilent, String receiptTemplateId) {
            this.printerName = printerName;
            this.paperSize = paperSize;
            this.customWidthMm = customWidthMm;
            this.customHeightMm = customHeightMm;
            this.orientation = orientation;
            this.colorMode = colorMode;
            this.copies = copies;
            this.duplexMode = duplexMode;
            this.printSilent = printSilent;
            this.receiptTemplateId = receiptTemplateId;
        }

        public static Settings defaults() {
            return new Settings("", "A4", 80D, 200D, "portrait", "color", 1, "simplex", true, "classic");
        }

        public String getPrinterName() {
            return printerName;
        }

        public void setPrinterName(String printerName) {
            this.printerName = printerName;
        }

        public String getPaperSize() {
            return paperSize;
        }

        public void setPaperSize(String paperSize) {
            this.paperSize = paperSize;
        }

        public Double getCustomWidthMm() {
            return customWidthMm;
        }

        public void setCustomWidthMm(Double customWidthMm) {
            this.customWidthMm = customWidthMm;
        }

        public Double getCustomHeightMm() {
            return customHeightMm;
        }

        public void setCustomHeightMm(Double customHeightMm) {
            this.customHeightMm = customHeightMm;
        }

        public String getOrientation() {
            return orientation;
        }

        public void setOrientation(String orientation) {
            this.orientation = orientation;
        }

        public String getColorMode() {
            return colorMode;
        }

        public void setColorMode(String colorMode) {
            this.colorMode = colorMode;
        }

        public Integer getCopies() {
            return copies;
        }

        public void setCopies(Integer copies) {
            this.copies = copies;
        }

        public String getDuplexMode() {
            return duplexMode;
        }

        public void setDuplexMode(String duplexMode) {
            this.duplexMode = duplexMode;
        }

        public Boolean getPrintSilent() {
            return printSilent;
        }

        public void setPrintSilent(Boolean printSilent) {
            this.printSilent = printSilent;
        }

        public String getReceiptTemplateId() {
            return receiptTemplateId;
        }

        public void setReceiptTemplateId(String receiptTemplateId) {
            this.receiptTemplateId = receiptTemplateId;
        }
    }
}

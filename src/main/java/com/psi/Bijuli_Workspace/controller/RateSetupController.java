package com.psi.Bijuli_Workspace.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.ratesetupdto.AmpereRatingDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.BillingSettingsDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.CustomerTypeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.RateDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.SetupChargeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.SetupSubchargeDTO;
import com.psi.Bijuli_Workspace.dto.ratesetupdto.VatRuleDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.TransformerDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ZoneDTO;
import com.psi.Bijuli_Workspace.service.RateSetupService;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/billing")
public class RateSetupController {
    @Autowired
    private RateSetupService billingSettingsService;

    @GetMapping("/settings")
    public ResponseEntity<BillingSettingsDTO> getBillingSettings() {
        return ResponseEntity.ok(billingSettingsService.getBillingSettings());
    }

    // Ampere Rating Endpoints
    @GetMapping("/ampere-ratings")
    public ResponseEntity<List<AmpereRatingDTO>> getAmpereRatings() {
        return ResponseEntity.ok(billingSettingsService.getAmpereRatings());
    }

    @PostMapping("/ampere-ratings")
    public ResponseEntity<AmpereRatingDTO> addAmpereRating(@RequestBody AmpereRatingDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new ampere rating",
                dto.getAmpereRating().toString());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addAmpereRating(dto.getAmpereRating()));
    }

    @PutMapping("/ampere-ratings/{id}")
    public ResponseEntity<AmpereRatingDTO> updateAmpereRating(@PathVariable Long id, @RequestBody AmpereRatingDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Updated ampere rating",
                dto.getAmpereRating().toString());
        return ResponseEntity.ok(billingSettingsService.updateAmpereRating(id, dto.getAmpereRating()));
    }

    @DeleteMapping("/ampere-ratings/{id}")
    public ResponseEntity<Void> deleteAmpereRating(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted ampere rating",
                "0");
        billingSettingsService.deleteAmpereRating(id);
        return ResponseEntity.noContent().build();
    }

    // Customer Type Endpoints
    @GetMapping("/customer-types")
    public ResponseEntity<List<CustomerTypeDTO>> getCustomerTypes() {
        return ResponseEntity.ok(billingSettingsService.getCustomerTypes());
    }

    @PostMapping("/customer-types")
    public ResponseEntity<CustomerTypeDTO> addCustomerType(@RequestBody CustomerTypeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new customer type",
                dto.getCustomerTypeName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addCustomerType(dto.getCustomerTypeName()));
    }

    @PutMapping("/customer-types/{id}")
    public ResponseEntity<CustomerTypeDTO> updateCustomerType(@PathVariable Long id, @RequestBody CustomerTypeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Updated customer type",
                dto.getCustomerTypeName());
        return ResponseEntity.ok(billingSettingsService.updateCustomerType(id, dto.getCustomerTypeName()));
    }

    @DeleteMapping("/customer-types/{id}")
    public ResponseEntity<Void> deleteCustomerType(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted customer type",
                "0");
        billingSettingsService.deleteCustomerType(id);
        return ResponseEntity.noContent().build();
    }

    // Transformer Endpoints
    @GetMapping("/transformers")
    public ResponseEntity<List<TransformerDTO>> getTransformers() {
        return ResponseEntity.ok(billingSettingsService.getTransformers());
    }

    @PostMapping("/transformers")
    public ResponseEntity<TransformerDTO> addTransformer(@RequestBody TransformerDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new transformer",
                dto.getTransformerName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addTransformer(dto.getTransformerName()));
    }

    @PutMapping("/transformers/{id}")
    public ResponseEntity<TransformerDTO> updateTransformer(@PathVariable Long id, @RequestBody TransformerDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Updated transformer",
                dto.getTransformerName());
        return ResponseEntity.ok(billingSettingsService.updateTransformer(id, dto.getTransformerName()));
    }

    @DeleteMapping("/transformers/{id}")
    public ResponseEntity<Void> deleteTransformer(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted transformer",
                "0");
        billingSettingsService.deleteTransformer(id);
        return ResponseEntity.noContent().build();
    }

    // Zone Endpoints
    @GetMapping("/zones")
    public ResponseEntity<List<ZoneDTO>> getZones() {
        return ResponseEntity.ok(billingSettingsService.getZones());
    }

    @PostMapping("/zones")
    public ResponseEntity<ZoneDTO> addZone(@RequestBody ZoneDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(username, 0L, "Added new zone", dto.getZoneName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addZone(dto.getZoneName()));
    }

    @PutMapping("/zones/{id}")
    public ResponseEntity<ZoneDTO> updateZone(@PathVariable Long id, @RequestBody ZoneDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(username, id, "Updated zone", dto.getZoneName());
        return ResponseEntity.ok(billingSettingsService.updateZone(id, dto.getZoneName()));
    }

    @DeleteMapping("/zones/{id}")
    public ResponseEntity<Void> deleteZone(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(username, id, "Deleted zone", "0");
        billingSettingsService.deleteZone(id);
        return ResponseEntity.noContent().build();
    }

    // Setup Charge Endpoints
    @GetMapping("/setup-charges")
    public ResponseEntity<List<SetupChargeDTO>> getSetupCharges() {
        return ResponseEntity.ok(billingSettingsService.getSetupCharges());
    }

    @PostMapping("/setup-charges")
    public ResponseEntity<SetupChargeDTO> addSetupCharge(@RequestBody SetupChargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // get username from authentication from filter JwtAuthenticationFilter

        // Check if the user is authenticated
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new setup charge",
                dto.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addSetupCharge(dto.getName()));
    }

    @PutMapping("/setup-charges/{id}")
    public ResponseEntity<SetupChargeDTO> updateSetupCharge(@PathVariable Long id, @RequestBody SetupChargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Updatad setup charge",
                dto.getName());
        return ResponseEntity.ok(billingSettingsService.updateSetupCharge(id, dto.getName()));
    }

    @DeleteMapping("/setup-charges/{id}")
    public ResponseEntity<Void> deleteSetupCharge(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted setup charge",
                "0");
        billingSettingsService.deleteSetupCharge(id);
        return ResponseEntity.noContent().build();
    }

    // Setup Subcharge Endpoints
    @GetMapping("/setup-subcharges")
    public ResponseEntity<List<SetupSubchargeDTO>> getSetupSubcharges() {
        return ResponseEntity.ok(billingSettingsService.getSetupSubcharges());
    }

    @PostMapping("/setup-subcharges")
    public ResponseEntity<SetupSubchargeDTO> addSetupSubcharge(@RequestBody SetupSubchargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new setup subcharge",
                dto.toString());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addSetupSubcharge(dto));
    }

    @PutMapping("/setup-subcharges/{id}")
    public ResponseEntity<SetupSubchargeDTO> updateSetupSubcharge(@PathVariable Long id,
            @RequestBody SetupSubchargeDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        System.out.println("Authenticated user: " + id + " " + dto.toString());
        ActivityLogger.log(
                username,
                id,
                "Updated setup subcharge",
                dto.toString());
        return ResponseEntity.ok(billingSettingsService.updateSetupSubcharge(id, dto));
    }

    @DeleteMapping("/setup-subcharges/{id}")
    public ResponseEntity<Void> deleteSetupSubcharge(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted setup subcharge",
                "0");
        billingSettingsService.deleteSetupSubcharge(id);
        return ResponseEntity.noContent().build();
    }

    // Rate Endpoints
    @GetMapping("/rates/consumption")
    public ResponseEntity<List<RateDTO>> getConsumptionRates() {
        return ResponseEntity.ok(billingSettingsService.getConsumptionRates());
    }

    @GetMapping("/rates/penalty")
    public ResponseEntity<List<RateDTO>> getPenaltyRates() {
        return ResponseEntity.ok(billingSettingsService.getPenaltyRates());
    }

    @PostMapping("/rates")
    public ResponseEntity<RateDTO> addRate(@RequestBody RateDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        System.out.println("Authenticated user: " + dto.toString());
        ActivityLogger.log(
                username,
                0L,
                "Added new rate",
                dto.getRateType().toString());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addRate(dto));
    }

    @PutMapping("/rates/{id}")
    public ResponseEntity<RateDTO> updateRate(@PathVariable Long id, @RequestBody RateDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Updated rate",
                dto.toString());
        return ResponseEntity.ok(billingSettingsService.updateRate(id, dto));
    }

    @DeleteMapping("/rates/{id}")
    public ResponseEntity<Void> deleteRate(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted rate",
                "0");
        billingSettingsService.deleteRate(id);
        return ResponseEntity.noContent().build();
    }

    // VAT Rule Endpoints
    @GetMapping("/vat-rules")
    public ResponseEntity<List<VatRuleDTO>> getVatRules() {
        return ResponseEntity.ok(billingSettingsService.getVatRules());
    }

    @PostMapping("/vat-rules")
    public ResponseEntity<VatRuleDTO> addVatRule(@RequestBody VatRuleDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                0L,
                "Added new VAT rule",
                dto.getVatPercent() + "%");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(billingSettingsService.addVatRule(dto));
    }

    @PutMapping("/vat-rules/{id}")
    public ResponseEntity<VatRuleDTO> updateVatRule(@PathVariable Long id, @RequestBody VatRuleDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Updated VAT rule",
                dto.getVatPercent() + "%");
        return ResponseEntity.ok(billingSettingsService.updateVatRule(id, dto));
    }

    @DeleteMapping("/vat-rules/{id}")
    public ResponseEntity<Void> deleteVatRule(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        ActivityLogger.log(
                username,
                id,
                "Deleted VAT rule",
                "0");
        billingSettingsService.deleteVatRule(id);
        return ResponseEntity.noContent().build();
    }

    
}

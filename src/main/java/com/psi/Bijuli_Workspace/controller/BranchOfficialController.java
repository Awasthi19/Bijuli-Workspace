package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.BranchOfficialResponse;
import com.psi.Bijuli_Workspace.model.BranchOfficial;
import com.psi.Bijuli_Workspace.service.BranchOfficialService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/branch-officials")
public class BranchOfficialController {

    @Autowired
    private BranchOfficialService branchOfficialService;

    @GetMapping
    public ResponseEntity<List<BranchOfficialResponse>> getAllBranchOfficials() {
        List<BranchOfficialResponse> officials = branchOfficialService.getAllBranchOfficials();
        return ResponseEntity.ok(officials);
    }
    
    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<?> getBranchOfficialsByTenant(@PathVariable String tenantId) {
        try {
            TenantContext.setTenant(tenantId);
            List<BranchOfficialResponse> officials = branchOfficialService.getBranchOfficialsByTenant(tenantId);
            return ResponseEntity.ok(officials);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @GetMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> getBranchOfficialById(
            @PathVariable String tenantId,
            @PathVariable Long id) {
        try {
            TenantContext.setTenant(tenantId);
            BranchOfficialResponse official = branchOfficialService.getBranchOfficialById(tenantId, id);
            return ResponseEntity.ok(official);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping(value = "/tenant/{tenantId}", consumes = "multipart/form-data")
    public ResponseEntity<?> createBranchOfficial(
            @PathVariable String tenantId,
            @RequestPart("branchOfficial") BranchOfficial branchOfficial,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        
        try {
            TenantContext.setTenant(tenantId);
            System.out.println("Branch Official: " + branchOfficial);
            System.out.println("Photo: " + (photo != null ? photo.getOriginalFilename() : "null"));
            BranchOfficialResponse createdOfficial = branchOfficialService.createBranchOfficial(tenantId, branchOfficial, photo);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOfficial);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PutMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> updateBranchOfficial(
            @PathVariable String tenantId,
            @PathVariable Long id,
            @ModelAttribute BranchOfficial branchOfficial,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        
        try {
            TenantContext.setTenant(tenantId);
            BranchOfficialResponse updatedOfficial = branchOfficialService.updateBranchOfficial(tenantId, id, branchOfficial, photo);
            return ResponseEntity.ok(updatedOfficial);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @DeleteMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> deleteBranchOfficial(
            @PathVariable String tenantId,
            @PathVariable Long id) {
        try {
            TenantContext.setTenant(tenantId);
            branchOfficialService.deleteBranchOfficial(tenantId, id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Branch official deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }
}
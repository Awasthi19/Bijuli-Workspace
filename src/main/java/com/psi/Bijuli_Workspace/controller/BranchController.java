package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.dto.BranchResponse;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.service.BranchService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/branches")
public class BranchController {

    @Autowired
    private BranchService branchService;

    @GetMapping
    public ResponseEntity<?> getBranchesFromToken() {
        String tenantId = TenantContext.getTenant();
        if (tenantId == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "No tenant found in authorization token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        try {
            List<BranchResponse> branches = branchService.getBranchesByTenant(tenantId);
            return ResponseEntity.ok(branches);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<?> getBranchesByTenant(@PathVariable String tenantId) {
        try {
            TenantContext.setTenant(tenantId);
            List<BranchResponse> branches = branchService.getBranchesByTenant(tenantId);
            return ResponseEntity.ok(branches);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PutMapping("/tenant/{tenantId}")
    public ResponseEntity<?> upsertBranch(
            @PathVariable String tenantId,
            @RequestBody Branch branchDetails) {
        try {
            TenantContext.setTenant(tenantId);
            BranchResponse result = branchService.upsertBranch(tenantId, branchDetails);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PutMapping
    public ResponseEntity<?> upsertBranchFromToken(@RequestBody Branch branchDetails) {
        String tenantId = TenantContext.getTenant();
        if (tenantId == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "No tenant found in authorization token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        try {
            BranchResponse result = branchService.upsertBranch(tenantId, branchDetails);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping(value = "/photos", consumes = "multipart/form-data")
    public ResponseEntity<?> updateBranchPhotosFromToken(
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "logo", required = false) MultipartFile logo,
            @RequestPart(value = "titlePhoto", required = false) MultipartFile titlePhoto,
            @RequestPart(value = "receiptLogo", required = false) MultipartFile receiptLogo) {
        String tenantId = TenantContext.getTenant();
        if (tenantId == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "No tenant found in authorization token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        try {
            BranchResponse result = branchService.updateBranchPhotos(tenantId, photo, logo, titlePhoto, receiptLogo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    @PutMapping(value = "/tenant/{tenantId}/photos", consumes = "multipart/form-data")
    public ResponseEntity<?> updateBranchPhotos(
            @PathVariable String tenantId,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "logo", required = false) MultipartFile logo,
            @RequestPart(value = "titlePhoto", required = false) MultipartFile titlePhoto,
            @RequestPart(value = "receiptLogo", required = false) MultipartFile receiptLogo) {
        try {
            TenantContext.setTenant(tenantId);
            BranchResponse result = branchService.updateBranchPhotos(tenantId, photo, logo, titlePhoto, receiptLogo);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @DeleteMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> deleteBranch(
            @PathVariable String tenantId,
            @PathVariable Long id) {
        try {
            TenantContext.setTenant(tenantId);
            branchService.deleteBranch(tenantId, id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Branch deleted successfully");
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

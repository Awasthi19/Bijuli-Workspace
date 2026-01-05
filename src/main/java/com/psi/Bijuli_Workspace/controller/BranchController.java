package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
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
    public ResponseEntity<List<BranchResponse>> getAllBranches() {
        List<BranchResponse> branches = branchService.getAllBranches();
        return ResponseEntity.ok(branches);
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

    @GetMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> getBranchById(
            @PathVariable String tenantId,
            @PathVariable Long id) {
        try {
            TenantContext.setTenant(tenantId);
            BranchResponse branch = branchService.getBranchById(tenantId, id);
            return ResponseEntity.ok(branch);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping(value = "/tenant/{tenantId}", consumes = "multipart/form-data")
    public ResponseEntity<?> createBranch(
            @PathVariable String tenantId,
            @RequestPart("branch") String branchJson,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "logo", required = false) MultipartFile logo,
            @RequestPart(value = "titlePhoto", required = false) MultipartFile titlePhoto) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            Branch branch = mapper.readValue(branchJson, Branch.class);

            // intentional nulls
            branch.setPhoto(null);
            branch.setLogo(null);
            branch.setTitlephoto(null);

            TenantContext.setTenant(tenantId);

            BranchResponse createdBranch = branchService.createBranch(tenantId, branch, photo, logo, titlePhoto);

            return ResponseEntity.status(HttpStatus.CREATED).body(createdBranch);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/tenant/{tenantId}/{id}")
    public ResponseEntity<?> updateBranch(
            @PathVariable String tenantId,
            @PathVariable Long id,
            @ModelAttribute Branch branch,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "logo", required = false) MultipartFile logo,
            @RequestPart(value = "titlePhoto", required = false) MultipartFile titlePhoto) {

        try {
            TenantContext.setTenant(tenantId);
            BranchResponse updatedBranch = branchService.updateBranch(tenantId, id, branch, photo, logo, titlePhoto);
            return ResponseEntity.ok(updatedBranch);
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
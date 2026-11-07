package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterRequest;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseRegisterListResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterRequest;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdPurchaseReturnRegisterListResponse;
import com.psi.Bijuli_Workspace.exceptions.ApiResponse;
import com.psi.Bijuli_Workspace.service.IrdPurchaseRegisterService;
import com.psi.Bijuli_Workspace.service.IrdPurchaseReturnRegisterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ird")
public class IrdPurchaseRegisterController {
    private final IrdPurchaseRegisterService purchaseService;
    private final IrdPurchaseReturnRegisterService purchaseReturnService;

    public IrdPurchaseRegisterController(IrdPurchaseRegisterService purchaseService,
            IrdPurchaseReturnRegisterService purchaseReturnService) {
        this.purchaseService = purchaseService;
        this.purchaseReturnService = purchaseReturnService;
    }

    @GetMapping("/purchase-register")
    public ResponseEntity<ApiResponse<IrdPurchaseRegisterListResponse>> listPurchases(
            @RequestParam(required = false) Integer bsYear,
            @RequestParam(required = false) Integer bsMonth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase register rows fetched successfully",
                purchaseService.getRegister(bsYear, bsMonth)));
    }

    @PostMapping("/purchase-register")
    public ResponseEntity<ApiResponse<IrdPurchaseRegisterResponse>> createPurchase(
            @Valid @RequestBody IrdPurchaseRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Purchase register row created successfully",
                        purchaseService.create(request)));
    }

    @PutMapping("/purchase-register/{id}")
    public ResponseEntity<ApiResponse<IrdPurchaseRegisterResponse>> updatePurchase(
            @PathVariable Long id, @Valid @RequestBody IrdPurchaseRegisterRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase register row updated successfully",
                purchaseService.update(id, request)));
    }

    @DeleteMapping("/purchase-register/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePurchase(@PathVariable Long id) {
        purchaseService.delete(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase register row deleted successfully"));
    }

    @GetMapping("/purchase-return-register")
    public ResponseEntity<ApiResponse<IrdPurchaseReturnRegisterListResponse>> listPurchaseReturns(
            @RequestParam(required = false) Integer bsYear,
            @RequestParam(required = false) Integer bsMonth) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase return register rows fetched successfully",
                purchaseReturnService.getRegister(bsYear, bsMonth)));
    }

    @PostMapping("/purchase-return-register")
    public ResponseEntity<ApiResponse<IrdPurchaseReturnRegisterResponse>> createPurchaseReturn(
            @Valid @RequestBody IrdPurchaseReturnRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Purchase return register row created successfully",
                        purchaseReturnService.create(request)));
    }

    @PutMapping("/purchase-return-register/{id}")
    public ResponseEntity<ApiResponse<IrdPurchaseReturnRegisterResponse>> updatePurchaseReturn(
            @PathVariable Long id, @Valid @RequestBody IrdPurchaseReturnRegisterRequest request) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase return register row updated successfully",
                purchaseReturnService.update(id, request)));
    }

    @DeleteMapping("/purchase-return-register/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePurchaseReturn(@PathVariable Long id) {
        purchaseReturnService.delete(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Purchase return register row deleted successfully"));
    }
}

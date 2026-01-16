package com.psi.Bijuli_Workspace.accounting.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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

import com.psi.Bijuli_Workspace.accounting.dto.voucher.CreateVoucherRequest;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.UpdateVoucherRequest;
import com.psi.Bijuli_Workspace.accounting.dto.voucher.VoucherDTO;
import com.psi.Bijuli_Workspace.accounting.enums.VoucherStatus;
import com.psi.Bijuli_Workspace.accounting.service.VoucherService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vouchers")
public class VoucherController {

    private final VoucherService voucherService;

    public VoucherController(VoucherService voucherService) {
        this.voucherService = voucherService;
    }

    // ===========================
    // READ
    // ===========================

    @GetMapping
    public ResponseEntity<List<VoucherDTO>> getAllVouchers(
            @RequestParam Long financialYearId,
            @RequestParam(required = false) VoucherStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @RequestParam(required = false) String search) {

        List<VoucherDTO> vouchers;

        if (search != null && !search.isBlank()) {
            vouchers = voucherService.searchVouchers(search, financialYearId);
        } else if (startDate != null && endDate != null) {
            vouchers = voucherService.getVouchersByDateRange(startDate, endDate);
        } else if (status != null) {
            vouchers = voucherService.getVouchersByStatus(status, financialYearId);
        } else {
            vouchers = voucherService.getAllVouchers(financialYearId);
        }

        return ResponseEntity.ok(vouchers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VoucherDTO> getVoucherById(
            @PathVariable Long id,
            @RequestParam Long financialYearId) {

        VoucherDTO voucher = voucherService.getVoucherById(id, financialYearId);
        return ResponseEntity.ok(voucher);
    }

    @GetMapping("/no/{voucherNo}")
    public ResponseEntity<VoucherDTO> getVoucherByNo(@PathVariable String voucherNo) {
        VoucherDTO voucher = voucherService.getVoucherByNo(voucherNo);
        return ResponseEntity.ok(voucher);
    }

    // ===========================
    // WRITE
    // ===========================

    @PostMapping
    public ResponseEntity<VoucherDTO> createVoucher(
            @Valid @RequestBody CreateVoucherRequest request) {

        VoucherDTO voucher = voucherService.createVoucher(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(voucher);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VoucherDTO> updateVoucher(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVoucherRequest request) {

        VoucherDTO voucher = voucherService.updateVoucher(id, request);
        return ResponseEntity.ok(voucher);
    }

    @PostMapping("/{id}/post")
    public ResponseEntity<VoucherDTO> postVoucher(@PathVariable Long id) {
        VoucherDTO voucher = voucherService.postVoucher(id);
        return ResponseEntity.ok(voucher);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<VoucherDTO> cancelVoucher(@PathVariable Long id) {
        VoucherDTO voucher = voucherService.cancelVoucher(id);
        return ResponseEntity.ok(voucher);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVoucher(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResponseEntity.noContent().build();
    }
}

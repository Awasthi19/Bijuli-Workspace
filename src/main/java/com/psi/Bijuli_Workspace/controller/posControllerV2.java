package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2DownloadDataDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadRequestDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadResponseDTO;
import com.psi.Bijuli_Workspace.service.BranchService;
import com.psi.Bijuli_Workspace.service.posServiceV2;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/pos/v2")
public class posControllerV2 {

    @Autowired
    private posServiceV2 posServiceV2;

    @Autowired
    private BranchService branchService;

    @GetMapping("/download")
    public ResponseEntity<?> download() {
        try {
            PosV2DownloadDataDTO data = posServiceV2.getDownloadSnapshot();
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestBody PosV2SyncUploadRequestDTO payload) {
        try {
            PosV2SyncUploadResponseDTO response = posServiceV2.uploadSync(payload);
            ActivityLogger.log(payload.getDeviceId(), null, "POS v2 sync upload", payload.getSyncSessionId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/settings")
    public ResponseEntity<?> getSettings() {
        try {
            return ResponseEntity.ok(branchService.getPosSettings());
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @PutMapping(value = "/settings", consumes = "multipart/form-data")
    public ResponseEntity<?> updateSettings(
            @RequestParam(required = false) String footerNote,
            @RequestParam(required = false) String phoneNumber,
            @RequestPart(required = false) MultipartFile receiptLogo) {
        try {
            return ResponseEntity.ok(branchService.updateAllPosSettings(footerNote, phoneNumber, receiptLogo));
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    private ResponseEntity<?> error(String message, HttpStatus status) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", message);
        return new ResponseEntity<>(errorResponse, status);
    }
}

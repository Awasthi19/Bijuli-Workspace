package com.psi.Bijuli_Workspace.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadRequestDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v2.PosV2SyncUploadResponseDTO;
import com.psi.Bijuli_Workspace.dto.posdto.v3.PosV3DownloadDataDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.ZoneDTO;
import com.psi.Bijuli_Workspace.service.BranchService;
import com.psi.Bijuli_Workspace.service.RateSetupService;
import com.psi.Bijuli_Workspace.service.posServiceV3;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/pos/v4")
public class posControllerV4 {

    @Autowired
    private posServiceV3 posServiceV3;
    @Autowired
    private BranchService branchService;
    @Autowired
    private RateSetupService rateSetupService;

    @GetMapping("/download")
    public ResponseEntity<?> download(@RequestParam(name = "zone", required = false) Long zoneId) {
        try {
            PosV3DownloadDataDTO data = posServiceV3.getDownloadSnapshotV4(zoneId);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return error(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/zones")
    public ResponseEntity<List<ZoneDTO>> getZones() {
        return ResponseEntity.ok(rateSetupService.getZones());
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestBody PosV2SyncUploadRequestDTO payload) {
        try {
            PosV2SyncUploadResponseDTO response = posServiceV3.uploadSync(payload);
            ActivityLogger.log(payload.getDeviceId(), null, "POS v4 sync upload", payload.getSyncSessionId());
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

    private ResponseEntity<?> error(String message, HttpStatus status) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", message);
        return new ResponseEntity<>(errorResponse, status);
    }
}

package com.psi.Bijuli_Workspace.dto.posdto.v2;

import java.util.ArrayList;
import java.util.List;

import com.psi.Bijuli_Workspace.dto.MeterReadingChargeDTO;

public class PosV2SyncUploadRequestDTO {
    private String deviceId;
    private String syncSessionId;
    private List<MeterReadingChargeDTO> readings = new ArrayList<>();
    private List<PosV2PaymentIntentDTO> payments = new ArrayList<>();

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getSyncSessionId() {
        return syncSessionId;
    }

    public void setSyncSessionId(String syncSessionId) {
        this.syncSessionId = syncSessionId;
    }

    public List<MeterReadingChargeDTO> getReadings() {
        return readings;
    }

    public void setReadings(List<MeterReadingChargeDTO> readings) {
        this.readings = readings;
    }

    public List<PosV2PaymentIntentDTO> getPayments() {
        return payments;
    }

    public void setPayments(List<PosV2PaymentIntentDTO> payments) {
        this.payments = payments;
    }
}

package com.psi.Bijuli_Workspace.dto.ird;

import java.time.LocalDateTime;

public record IrdSyncJobStatusResponse(
        String jobId,
        int periodYear,
        int periodMonth,
        String syncType,
        String status,
        int totalCount,
        int processedCount,
        int successCount,
        int failedCount,
        String currentItem,
        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime completedAt) {
}

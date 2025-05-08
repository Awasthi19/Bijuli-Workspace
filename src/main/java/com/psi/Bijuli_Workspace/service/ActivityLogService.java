package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.model.ActivityLog;
import com.psi.Bijuli_Workspace.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public Page<ActivityLog> getActivityLogs(String filter, Pageable pageable) {
        if (filter == null || filter.trim().isEmpty()) {
            return activityLogRepository.findAll(pageable);
        }
        return activityLogRepository.findByFilter(filter.toLowerCase(), pageable);
    }
}
package com.psi.Bijuli_Workspace.utils;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.model.ActivityLog;
import com.psi.Bijuli_Workspace.repository.ActivityLogRepository;

import jakarta.annotation.PostConstruct;

@Component
public class ActivityLogger {

    private static ActivityLogRepository staticLogRepository;

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogger(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @PostConstruct
    private void initStaticLogger() {
        staticLogRepository = this.activityLogRepository;
    }

    /**
     * Method to log activity.
     * @param userId - ID of the user performing the action
     * @param customerNo - ID of the customer (optional)
     * @param action - action type (e.g., "CREATE_ADMINISTRATIVE_CHARGE")
     * @param description - detailed description of the action
     * @param value - value associated with the action (e.g., amount, reason)
     */
    public static void log(String userId, Long customerNo, String action,  String value) {
        ActivityLog log = new ActivityLog();
        
        log.setUsername(userId);
        log.setCustomerNo(customerNo);
        log.setAction(action);
        log.setValue(value);
        log.setTimestamp(LocalDateTime.now());

        staticLogRepository.save(log);
    }
}

package com.psi.Bijuli_Workspace.scheduler;

import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.model.IrdSyncJob;
import com.psi.Bijuli_Workspace.service.IrdSyncJobService;
import com.psi.Bijuli_Workspace.service.IrdSyncJobStateService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@Component
public class IrdSyncJobWorker {

    private static final Logger logger = LoggerFactory.getLogger(IrdSyncJobWorker.class);

    private final IrdSyncJobService jobService;
    private final IrdSyncJobStateService stateService;
    private final TenantProperties tenantProperties;
    private final Executor executor;

    public IrdSyncJobWorker(IrdSyncJobService jobService, IrdSyncJobStateService stateService,
            TenantProperties tenantProperties, @Qualifier("irdSyncTaskExecutor") Executor executor) {
        this.jobService = jobService;
        this.stateService = stateService;
        this.tenantProperties = tenantProperties;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${ird.sync.worker.poll-delay-ms:1000}")
    public void dispatchQueuedJobs() {
        for (String tenant : tenantProperties.getSchemas()) {
            TenantContext.setTenant(tenant);
            try {
                stateService.deleteExpired();
                Optional<IrdSyncJob> job = jobService.claimNext();
                if (job.isEmpty()) continue;
                try {
                    executor.execute(() -> runJob(tenant, job.get().getId()));
                } catch (RejectedExecutionException ex) {
                    stateService.fail(job.get().getId(), "IRD sync worker queue is full");
                }
            } catch (Exception ex) {
                logger.error("Unable to dispatch IRD sync job for tenant {}", tenant, ex);
            } finally {
                TenantContext.clear();
            }
        }
    }

    private void runJob(String tenant, String jobId) {
        TenantContext.setTenant(tenant);
        try {
            jobService.process(jobId);
        } catch (Exception ex) {
            stateService.fail(jobId, ex.getMessage());
            logger.error("IRD sync job {} failed for tenant {}", jobId, tenant, ex);
        } finally {
            TenantContext.clear();
        }
    }
}

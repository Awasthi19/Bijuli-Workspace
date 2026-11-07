package com.psi.Bijuli_Workspace.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.model.IrdSyncJob;
import com.psi.Bijuli_Workspace.repository.IrdSyncJobRepository;

@Service
public class IrdSyncJobStateService {

    private final IrdSyncJobRepository repository;

    public IrdSyncJobStateService(IrdSyncJobRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateProgress(String jobId, IrdPeriodService.SyncProgress progress) {
        repository.findById(jobId).ifPresent(job -> {
            if (!IrdSyncJob.RUNNING.equals(job.getStatus())) return;
            job.setProcessedCount(progress.processed());
            job.setTotalCount(progress.total());
            job.setSuccessCount(progress.successful());
            job.setFailedCount(progress.failed());
            job.setCurrentItem(progress.currentItem());
            repository.save(job);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void complete(String jobId, int total, int successful, int failed) {
        repository.findById(jobId).ifPresent(job -> {
            job.setStatus(IrdSyncJob.COMPLETED);
            job.setTotalCount(total);
            job.setProcessedCount(total);
            job.setSuccessCount(successful);
            job.setFailedCount(failed);
            job.setCompletedAt(LocalDateTime.now());
            job.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            repository.save(job);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(String jobId, String message) {
        repository.findById(jobId).ifPresent(job -> {
            job.setStatus(IrdSyncJob.FAILED);
            job.setErrorMessage(shortMessage(message));
            job.setCompletedAt(LocalDateTime.now());
            job.setExpiresAt(LocalDateTime.now().plusMinutes(30));
            repository.save(job);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int deleteExpired() {
        return repository.deleteExpired(LocalDateTime.now());
    }

    private String shortMessage(String message) {
        String value = message == null || message.isBlank() ? "IRD sync failed" : message;
        return value.substring(0, Math.min(2000, value.length()));
    }
}

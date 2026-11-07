package com.psi.Bijuli_Workspace.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import com.psi.Bijuli_Workspace.dto.CbmsSyncResult;
import com.psi.Bijuli_Workspace.dto.ird.IrdSubmissionResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdSyncJobAcceptedResponse;
import com.psi.Bijuli_Workspace.dto.ird.IrdSyncJobStatusResponse;
import com.psi.Bijuli_Workspace.model.IrdSyncJob;
import com.psi.Bijuli_Workspace.repository.CreditNoteRepository;
import com.psi.Bijuli_Workspace.repository.IrdSyncJobRepository;
import com.psi.Bijuli_Workspace.repository.MeterReadingChargeRepository;

@Service
public class IrdSyncJobService {

    private static final Set<String> ACTIVE_STATUSES = Set.of(IrdSyncJob.QUEUED, IrdSyncJob.RUNNING);

    private final IrdSyncJobRepository jobRepository;
    private final IrdSyncJobStateService stateService;
    private final MeterReadingChargeRepository invoiceRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final IrdPeriodService periodService;

    public IrdSyncJobService(IrdSyncJobRepository jobRepository, IrdSyncJobStateService stateService,
            MeterReadingChargeRepository invoiceRepository, CreditNoteRepository creditNoteRepository,
            IrdPeriodService periodService) {
        this.jobRepository = jobRepository;
        this.stateService = stateService;
        this.invoiceRepository = invoiceRepository;
        this.creditNoteRepository = creditNoteRepository;
        this.periodService = periodService;
    }

    @Transactional
    public IrdSyncJobAcceptedResponse start(int year, int month, IrdPeriodService.SyncScope scope, String userId) {
        periodService.validateSyncPeriod(year, month);
        Optional<IrdSyncJob> active = jobRepository.findActiveForPeriod(year, month, ACTIVE_STATUSES);
        if (active.isPresent()) {
            throw new IllegalStateException("A sync is already running for this period");
        }

        int total = countItems(year, month, scope);
        IrdSyncJob job = new IrdSyncJob();
        job.setPeriodYear(year);
        job.setPeriodMonth(month);
        job.setSyncType(scope.name());
        job.setStatus(IrdSyncJob.QUEUED);
        job.setTotalCount(total);
        job.setRequestedBy(userId);
        try {
            jobRepository.saveAndFlush(job);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("A sync is already running for this period", ex);
        }
        return new IrdSyncJobAcceptedResponse(job.getId(), job.getStatus());
    }

    @Transactional
    public Optional<IrdSyncJob> claimNext() {
        Optional<IrdSyncJob> next = jobRepository.findFirstByStatusAndExpiresAtAfterOrderByCreatedAtAsc(
                IrdSyncJob.QUEUED, LocalDateTime.now());
        if (next.isEmpty()) return Optional.empty();

        IrdSyncJob job = next.get();
        job.setStatus(IrdSyncJob.RUNNING);
        job.setStartedAt(LocalDateTime.now());
        jobRepository.save(job);
        return Optional.of(job);
    }

    @Transactional(readOnly = true)
    public IrdSyncJobStatusResponse status(String jobId) {
        IrdSyncJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Sync job not found or expired"));
        return toStatus(job);
    }

    public void process(String jobId) {
        IrdSyncJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalStateException("Sync job disappeared before processing"));
        IrdPeriodService.SyncScope scope = IrdPeriodService.SyncScope.valueOf(job.getSyncType());
        Consumer<IrdPeriodService.SyncProgress> progress = update -> stateService.updateProgress(jobId, update);

        try {
            IrdSubmissionResponse result = periodService.sync(job.getPeriodYear(), job.getPeriodMonth(),
                    job.getRequestedBy(), scope, progress);
            List<CbmsSyncResult> allResults = new java.util.ArrayList<>(result.invoiceResults());
            allResults.addAll(result.creditNoteResults());
            int successful = (int) allResults.stream().filter(CbmsSyncResult::synced).count();
            stateService.complete(jobId, allResults.size(), successful, allResults.size() - successful);
        } catch (Exception ex) {
            stateService.fail(jobId, ex.getMessage());
        }
    }

    private int countItems(int year, int month, IrdPeriodService.SyncScope scope) {
        int invoices = scope == IrdPeriodService.SyncScope.INVOICES || scope == IrdPeriodService.SyncScope.BOTH
                ? invoiceRepository.findByYearAndMonthAndInvoiceNumberIsNotNullAndInvoiceCancelledFalseOrderByUploadDateAsc(
                        year, month).size()
                : 0;
        int creditNotes = scope == IrdPeriodService.SyncScope.CREDIT_NOTES || scope == IrdPeriodService.SyncScope.BOTH
                ? creditNoteRepository.findByOriginalInvoicePeriod(year, month).size()
                : 0;
        return invoices + creditNotes;
    }

    private IrdSyncJobStatusResponse toStatus(IrdSyncJob job) {
        return new IrdSyncJobStatusResponse(job.getId(), job.getPeriodYear(), job.getPeriodMonth(),
                job.getSyncType(), job.getStatus(), job.getTotalCount(), job.getProcessedCount(),
                job.getSuccessCount(), job.getFailedCount(), job.getCurrentItem(), job.getErrorMessage(),
                job.getCreatedAt(), job.getCompletedAt());
    }
}

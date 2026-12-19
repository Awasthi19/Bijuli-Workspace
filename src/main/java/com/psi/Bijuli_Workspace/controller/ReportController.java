package com.psi.Bijuli_Workspace.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.DashboardData;
import com.psi.Bijuli_Workspace.dto.CancelledInvoiceResponse;
import com.psi.Bijuli_Workspace.dto.additional_report.GeneralReportWithReceipts;
import com.psi.Bijuli_Workspace.dto.reportdto.BalanceSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.AdminStatementDtos.Statement;
import com.psi.Bijuli_Workspace.dto.reportdto.ChargedReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.CustomerDueDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReceiptDetailDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.LedgerReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MeterReadingDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyRange;
import com.psi.Bijuli_Workspace.dto.reportdto.OfficePhotos;
import com.psi.Bijuli_Workspace.dto.reportdto.ReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.UnitConsumptionData;
import com.psi.Bijuli_Workspace.dto.reportdto.VatIssuedInvoiceDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.VatIssuedReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.YearlyReportDTO;
import com.psi.Bijuli_Workspace.model.Branch;
import com.psi.Bijuli_Workspace.service.AdditionalReportService;
import com.psi.Bijuli_Workspace.service.AdminStatementService;
import com.psi.Bijuli_Workspace.service.CustomerService;
import com.psi.Bijuli_Workspace.service.MeterRankingService;
import com.psi.Bijuli_Workspace.service.ReportService;
import com.psi.Bijuli_Workspace.service.SalesRegisterExportService;
import com.psi.Bijuli_Workspace.service.TaxInvoiceService;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private AdditionalReportService additionalReportService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private MeterRankingService meterRankingService;

    @Autowired
    private SalesRegisterExportService salesRegisterExportService;

    @Autowired
    private TaxInvoiceService taxInvoiceService;

    @Autowired
    private AdminStatementService adminStatementService;

    @GetMapping("/meter-reading")
    public ResponseEntity<Page<MeterReadingDTO>> getMeterReadings(
            @RequestParam Long customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<MeterReadingDTO> details = reportService.getMeterReadingDetails(customerId, page, size);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/meter-reading/by-year")
    public ResponseEntity<List<MeterReadingDTO>> getMeterReadingsByYear(@RequestParam Long customerId,
            @RequestParam int year) {
        List<MeterReadingDTO> details = reportService.getMeterReadingDetailsByYear(customerId, year);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/ledger")
    public ResponseEntity<Page<LedgerReportDTO>> getLedger(
            @RequestParam Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @PageableDefault(size = 12, sort = { "date", "id" }, direction = Sort.Direction.DESC) Pageable pageable) {
        Page<LedgerReportDTO> page = reportService.getLedgerDetails(customerId, startDate, endDate, pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/statement")
    public ResponseEntity<Statement> getStatement(
            @RequestParam Long customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(adminStatementService.statement(
                customerId, page, size, startDate, endDate));
    }

    @GetMapping("/ledger/by-year")
    public ResponseEntity<List<LedgerReportDTO>> getLedgerByYear(@RequestParam Long customerId,
            @RequestParam int year) {
        List<LedgerReportDTO> details = reportService.getLedgerDetailsByYear(customerId, year);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/general-report")
    public ResponseEntity<ReportDTO> getGeneralReport(@RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        ReportDTO report = reportService.getGeneralReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/charged-report")
    public ResponseEntity<ChargedReportDTO> getChargedReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getChargedReport(startDate, endDate));
    }

    @GetMapping("/daily-report")
    public ResponseEntity<List<DailyReceiptDetailDTO>> getDailyReport(@RequestParam LocalDate date) {
        List<DailyReceiptDetailDTO> report = reportService.getDailyReport(date);
        return ResponseEntity.ok(report);
    }

    @PostMapping("/yearly-report")
    public ResponseEntity<YearlyReportDTO> getYearlyReport(@RequestBody List<MonthlyRange> monthRanges) {
        YearlyReportDTO report = reportService.getYearlySummaries(monthRanges);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/customers/overdue")
    public ResponseEntity<Page<CustomerDueDTO>> getOverdueCustomers(
            @RequestParam(defaultValue = "3") Integer months,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(defaultValue = "balance,desc") String sort) {

        String[] sortParams = sort.split(",");
        Sort.Direction direction = sortParams.length > 1 && sortParams[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortParams[0]));
        Page<CustomerDueDTO> result = reportService.getCustomersWhoHaveNotPaidSinceMonths(months, pageable);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardData> getBalanceSummaryDueAdvance(@RequestParam int year, @RequestParam int month) {
        // Get balance summary
        BalanceSummary balanceSummary = reportService.getBalanceSummary();

        // Get unit consumption data for the specified year
        UnitConsumptionData consumptionData = reportService.getUnitConsumptionByYear(year, month);

        // Build response
        DashboardData dashboardData = new DashboardData();
        dashboardData.setAdvance(balanceSummary.getAdvance());
        dashboardData.setDue(balanceSummary.getDue());
        dashboardData.setApplicablePenalty(reportService.getTotalApplicablePenalty());
        dashboardData.setTotalCustomers(customerService.getTotalCustomers());
        dashboardData.setTotalUnitConsumption(consumptionData.getTotalUnits());
        dashboardData.setMonthlyUnitConsumption(consumptionData.getMonthlyConsumption());

        return ResponseEntity.ok(dashboardData);
    }

    @GetMapping("/office-photos")
    public ResponseEntity<OfficePhotos> getOfficePhotos() {
        Branch branch = reportService.getBranchDetails();
        OfficePhotos officePhotos = new OfficePhotos();
        if (branch != null) {
            officePhotos.setLogo(branch.getLogo());
            officePhotos.setPhoto(branch.getPhoto());
            officePhotos.setTitlephoto(branch.getTitlephoto());
        }
        return ResponseEntity.ok(officePhotos);
    }

    @GetMapping("/general-report-with-receipts")
    public ResponseEntity<GeneralReportWithReceipts> getGeneralReportWithReceipts(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        GeneralReportWithReceipts report = additionalReportService.getGeneralReportWithReceipts(startDate, endDate);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/cancelled-invoices")
    public ResponseEntity<List<CancelledInvoiceResponse>> getCancelledInvoices(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(taxInvoiceService.getCancelledInvoices(startDate, endDate));
    }

    @GetMapping("/unit-consumption-report")
    public ResponseEntity<Map<String, Object>> getUnitConsumptionReport(@RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(meterRankingService.getMeterRanking(year, month));
    }

    @GetMapping("/vat-issued/invoices")
    public ResponseEntity<List<VatIssuedInvoiceDTO>> getVatIssuedInvoices(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getVatIssuedInvoices(startDate, endDate));
    }

    @GetMapping("/vat-issued")
    public ResponseEntity<VatIssuedReportDTO> getVatIssuedReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.getVatIssuedReport(startDate, endDate));
    }

    @PostMapping("/vat-issued/export")
    public ResponseEntity<byte[]> exportVatIssuedReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            org.springframework.security.core.Authentication authentication) {
        String user = authentication == null ? "system" : authentication.getName();
        var result = salesRegisterExportService.export(startDate, endDate, user);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sales-register-" + startDate + "-to-" + endDate + ".csv");
        headers.set("X-Invoices-Exported", Integer.toString(result.invoiceCount()));
        headers.set("X-Invoices-Synced", Integer.toString(result.syncedCount()));
        headers.set("X-Invoices-Sync-Failed", Integer.toString(result.failedSyncCount()));
        return ResponseEntity.ok().headers(headers).body(result.content());
    }

}

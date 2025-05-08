package com.psi.Bijuli_Workspace.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.psi.Bijuli_Workspace.dto.DashboardData;
import com.psi.Bijuli_Workspace.dto.reportdto.BalanceSummary;
import com.psi.Bijuli_Workspace.dto.reportdto.CustomerDueDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReceiptDetailDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.DailyReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.LedgerReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MeterReadingDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.MonthlyRange;
import com.psi.Bijuli_Workspace.dto.reportdto.OfficePhotos;
import com.psi.Bijuli_Workspace.dto.reportdto.ReportDTO;
import com.psi.Bijuli_Workspace.dto.reportdto.UnpaidList;
import com.psi.Bijuli_Workspace.dto.reportdto.YearlyReportDTO;
import com.psi.Bijuli_Workspace.service.ReportService;
import com.psi.Bijuli_Workspace.service.CustomerService;
import com.psi.Bijuli_Workspace.model.Branch;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @Autowired
    private CustomerService customerService;

    @GetMapping("/meter-reading")
    public ResponseEntity<List<MeterReadingDTO>> getMeterReadings(@RequestParam Long customerId) {
        List<MeterReadingDTO> details = reportService.getMeterReadingDetails(customerId);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/meter-reading/by-year")
    public ResponseEntity<List<MeterReadingDTO>> getMeterReadingsByYear(@RequestParam Long customerId,
            @RequestParam int year) {
        List<MeterReadingDTO> details = reportService.getMeterReadingDetailsByYear(customerId, year);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/ledger")
    public ResponseEntity<List<LedgerReportDTO>> getLedger(@RequestParam Long customerId) {
        List<LedgerReportDTO> details = reportService.getLedgerDetails(customerId);
        return ResponseEntity.ok(details);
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

    @GetMapping("/unpaid")
    public ResponseEntity<List<UnpaidList>> getUnpaidCustomers(@RequestParam Integer month) {
        return ResponseEntity.ok(reportService.getUnpaidCustomersList(month));
    }

    @GetMapping("/due-customers")
    public ResponseEntity<List<CustomerDueDTO>> getCustomerDueInfoWithPaymentNMonthsAgo(
            @RequestParam(defaultValue = "4") Integer n) {
        return ResponseEntity.ok(reportService.getCustomerDueInfoWithPaymentNMonthsAgo(n));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardData> getBalanceSummaryDueAdvance() {
        BalanceSummary balanceSummary = reportService.getBalanceSummary();
        DashboardData dashboardData = new DashboardData();
        dashboardData.setAdvance(balanceSummary.getAdvance());
        dashboardData.setDue(balanceSummary.getDue());
        dashboardData.setCustomerNo(customerService.getTotalCustomers());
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
    


    


}

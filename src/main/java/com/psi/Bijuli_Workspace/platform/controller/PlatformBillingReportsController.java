package com.psi.Bijuli_Workspace.platform.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.psi.Bijuli_Workspace.platform.repository.*;
import com.psi.Bijuli_Workspace.platform.repository.PlatformBillingCatalogRepository.HostingPlan;
import com.psi.Bijuli_Workspace.platform.service.*;

@RestController
@RequestMapping("/api/platform")
public class PlatformBillingReportsController {
    private final PlatformBillingCatalogRepository catalog;
    private final PlatformTenantRepository tenants;
    private final PlatformBillingReportService reports;
    public PlatformBillingReportsController(PlatformBillingCatalogRepository catalog,
            PlatformTenantRepository tenants, PlatformBillingReportService reports) {
        this.catalog = catalog; this.tenants = tenants; this.reports = reports;
    }
    @GetMapping("/billing/options")
    public Object options() {
        return Map.of("chargeTypes", catalog.types(), "todayBs", reports.todayBs());
    }
    public record TypeRequest(String name) {}
    @PostMapping("/billing/charge-types")
    public Object addType(@RequestBody TypeRequest request) {
        if (request.name() == null || request.name().isBlank() || request.name().trim().length() > 100)
            throw new IllegalArgumentException("Enter a charge type name of 1–100 characters");
        return catalog.addType(request.name().trim());
    }
    @GetMapping("/tenants/{identifier}/billing/hosting")
    public Object plan(@PathVariable String identifier) {
        requireTenant(identifier);
        return catalog.plan(identifier).map(p -> (Object) p).orElse(Map.of());
    }
    @PutMapping("/tenants/{identifier}/billing/hosting")
    @Transactional
    public Object savePlan(@PathVariable String identifier, @RequestBody HostingPlan plan) {
        requireTenant(identifier);
        PlatformBillingRules.month(plan.startMonthBs());
        PlatformBillingRules.money(plan.monthlyRate());
        catalog.savePlan(identifier, plan);
        return plan;
    }
    @GetMapping("/billing/reports")
    public Object report(@RequestParam(required = false) String tenant,
            @RequestParam(required = false) String asOfMonthBs) {
        return reports.report(tenant, asOfMonthBs);
    }
    private void requireTenant(String identifier) {
        tenants.findByIdentifier(identifier).orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
    }
}

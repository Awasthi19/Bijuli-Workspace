package com.psi.Bijuli_Workspace.inventory;

import static com.psi.Bijuli_Workspace.inventory.InventoryReportDtos.*;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.psi.Bijuli_Workspace.exceptions.ApiResponse;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

@RestController
@RequestMapping("/api/inventory/reports")
public class InventoryReportController {
    private final InventoryReportService reports;
    public InventoryReportController(InventoryReportService reports) { this.reports = reports; }

    @ModelAttribute
    public void requireTenant() {
        if (TenantContext.getTenant() == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tenant token required for inventory");
    }

    private static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ApiResponse<>(true, message, data));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<Summary>> summary(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return ok("Inventory period summary fetched", reports.summary(from,to));
    }

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<List<DocumentRow>>> documents(@RequestParam LocalDate from,
            @RequestParam LocalDate to, @RequestParam String type,
            @RequestParam(defaultValue="DOCUMENT") String groupBy) {
        return ok("Inventory document report fetched",reports.documents(from,to,type,groupBy));
    }

    @GetMapping("/accounts")
    public ResponseEntity<ApiResponse<List<AccountRow>>> accounts(@RequestParam LocalDate from,
            @RequestParam LocalDate to, @RequestParam(defaultValue="BUYER") String role) {
        return ok("Inventory account report fetched",reports.accounts(from,to,role));
    }

    @GetMapping("/stock-summary")
    public ResponseEntity<ApiResponse<List<StockRow>>> stockSummary(@RequestParam LocalDate from,
            @RequestParam LocalDate to) {
        return ok("Inventory stock summary fetched",reports.stockSummary(from,to));
    }

    @GetMapping("/stock-movements")
    public ResponseEntity<ApiResponse<Page<StockMovementRow>>> stockMovements(@RequestParam LocalDate from,
            @RequestParam LocalDate to, @RequestParam(required=false) Long productId,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="50") int size) {
        return ok("Inventory stock movements fetched",reports.stockMovements(from,to,productId,page,size));
    }
}

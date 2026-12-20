package com.psi.Bijuli_Workspace.inventory;

import static com.psi.Bijuli_Workspace.inventory.InventoryDtos.*;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.psi.Bijuli_Workspace.exceptions.ApiResponse;
import com.psi.Bijuli_Workspace.tenant.TenantContext;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService service;
    public InventoryController(InventoryService service) { this.service = service; }

    @ModelAttribute
    public void requireTenant() {
        if (TenantContext.getTenant() == null)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tenant token required for inventory");
    }

    private static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ApiResponse<>(true, message, data));
    }
    private static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(true, message, data));
    }

    @GetMapping("/parties")
    public ResponseEntity<ApiResponse<List<PartyView>>> parties() { return ok("Parties fetched", service.listParties()); }
    @PostMapping("/parties")
    public ResponseEntity<ApiResponse<PartyView>> createParty(@Valid @RequestBody PartyRequest request) {
        return created("Party created", service.createParty(request));
    }
    @GetMapping("/parties/{id}")
    public ResponseEntity<ApiResponse<PartyView>> party(@PathVariable long id) { return ok("Party fetched", service.getParty(id)); }
    @PutMapping("/parties/{id}")
    public ResponseEntity<ApiResponse<PartyView>> updateParty(@PathVariable long id, @Valid @RequestBody PartyRequest request) {
        return ok("Party updated", service.updateParty(id, request));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductView>>> products() { return ok("Products fetched", service.listProducts()); }
    @PostMapping("/products")
    public ResponseEntity<ApiResponse<ProductView>> createProduct(@Valid @RequestBody ProductRequest request) {
        return created("Product created", service.createProduct(request));
    }
    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductView>> product(@PathVariable long id) { return ok("Product fetched", service.getProduct(id)); }
    @PutMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductView>> updateProduct(@PathVariable long id, @Valid @RequestBody ProductRequest request) {
        return ok("Product updated", service.updateProduct(id, request));
    }
    @GetMapping("/products/{id}/movements")
    public ResponseEntity<ApiResponse<List<StockMovementView>>> movements(@PathVariable long id,
            @RequestParam(required = false) Long beforeId, @RequestParam(required = false) Integer limit) {
        return ok("Stock movements fetched", service.productMovements(id, beforeId, limit));
    }

    @GetMapping("/documents")
    public ResponseEntity<ApiResponse<List<DocumentView>>> documents(@RequestParam(required = false) String type,
            @RequestParam(required = false) String status, @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long partyId, @RequestParam(required = false) Long beforeId,
            @RequestParam(required = false) Integer limit) {
        return ok("Documents fetched", service.listDocuments(type, status, customerId, partyId, beforeId, limit));
    }
    @PostMapping("/documents")
    public ResponseEntity<ApiResponse<DocumentView>> createDocument(@Valid @RequestBody DocumentRequest request) {
        return created("Draft document created", service.createDocument(request));
    }
    @GetMapping("/documents/{id}")
    public ResponseEntity<ApiResponse<DocumentView>> document(@PathVariable long id) { return ok("Document fetched", service.getDocument(id)); }
    @PutMapping("/documents/{id}")
    public ResponseEntity<ApiResponse<DocumentView>> updateDocument(@PathVariable long id,
            @Valid @RequestBody DocumentRequest request) { return ok("Draft document updated", service.updateDocument(id, request)); }
    @PostMapping("/documents/{id}/post")
    public ResponseEntity<ApiResponse<DocumentView>> postDocument(@PathVariable long id) {
        return ok("Document posted", service.postDocument(id));
    }
    @PostMapping("/documents/{id}/post-and-pay")
    public ResponseEntity<ApiResponse<PostedAndPaidView>> postAndPay(@PathVariable long id,
            @Valid @RequestBody ImmediatePaymentRequest request) {
        return ok("Document posted and paid", service.postAndPay(id, request));
    }
    @PostMapping("/documents/{id}/cancel")
    public ResponseEntity<ApiResponse<DocumentView>> cancelDocument(@PathVariable long id) {
        return ok("Document cancelled", service.cancelDocument(id));
    }

    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<PaymentView>>> payments(@RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long partyId, @RequestParam(required = false) Long beforeId,
            @RequestParam(required = false) Integer limit) {
        return ok("Payments fetched", service.listPayments(customerId, partyId, beforeId, limit));
    }
    @PostMapping("/payments")
    public ResponseEntity<ApiResponse<PaymentView>> createPayment(@Valid @RequestBody PaymentRequest request) {
        return created("Payment posted", service.createPayment(request));
    }
    @GetMapping("/payments/{id}")
    public ResponseEntity<ApiResponse<PaymentView>> payment(@PathVariable long id) { return ok("Payment fetched", service.getPayment(id)); }
    @PostMapping("/payments/{id}/cancel")
    public ResponseEntity<ApiResponse<PaymentView>> cancelPayment(@PathVariable long id) {
        return ok("Payment cancelled", service.cancelPayment(id));
    }

    @GetMapping("/buyers/balance")
    public ResponseEntity<ApiResponse<BalanceView>> buyerBalance(@RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long partyId) {
        return ok("Buyer balance fetched", service.buyerBalance(customerId, partyId));
    }
    @GetMapping("/buyers/ledger")
    public ResponseEntity<ApiResponse<List<LedgerView>>> buyerLedger(@RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long partyId, @RequestParam(required = false) Long beforeId,
            @RequestParam(required = false) Integer limit) {
        return ok("Buyer ledger fetched", service.buyerLedger(customerId, partyId, beforeId, limit));
    }
    @GetMapping("/suppliers/{partyId}/balance")
    public ResponseEntity<ApiResponse<BalanceView>> supplierBalance(@PathVariable long partyId) {
        return ok("Supplier balance fetched", service.supplierBalance(partyId));
    }
    @GetMapping("/suppliers/{partyId}/ledger")
    public ResponseEntity<ApiResponse<List<LedgerView>>> supplierLedger(@PathVariable long partyId,
            @RequestParam(required = false) Long beforeId, @RequestParam(required = false) Integer limit) {
        return ok("Supplier ledger fetched", service.supplierLedger(partyId, beforeId, limit));
    }
}

package com.psi.Bijuli_Workspace.controller;

import com.psi.Bijuli_Workspace.service.DiscountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api")
public class DiscountController {

    @Autowired
    private DiscountService discountService;

    @PostMapping("/apply-discount")
    public ResponseEntity applyDiscount(@RequestBody Map<String, Object> requestBody) {
        Long customerId = Long.valueOf(requestBody.get("customerId").toString());
        BigDecimal discountAmount = new BigDecimal(requestBody.get("discountAmount").toString());
        String reason = (String) requestBody.get("reason");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String appliedBy = authentication.getName();

        String result = discountService.applyDiscount(customerId, discountAmount, appliedBy, reason);
        if ("Success".equals(result)) {
            ActivityLogger.log(appliedBy, customerId, "Discount Applied", discountAmount.toString());
            return ResponseEntity.ok("Discount applied successfully");
        } else {
            return ResponseEntity.badRequest().body("Failed to apply discount");
        }
    }
}
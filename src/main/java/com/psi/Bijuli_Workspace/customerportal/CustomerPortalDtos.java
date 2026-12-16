package com.psi.Bijuli_Workspace.customerportal;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public final class CustomerPortalDtos {
    private CustomerPortalDtos() {
    }

    public record LoginRequest(
            @NotBlank String tenant,
            @NotBlank @Pattern(regexp = "[0-9]{1,9}") String customerNo,
            @NotBlank String mobileNumber) {
    }

    public record Profile(String customerNo, Long onlinePaymentCustomerNumber,
            String customerName, String tenant, String maskedMobileNumber) {
    }

    public record LoginResponse(String token, String tokenType, Long expiresInSeconds, Profile customer) {
    }

    public record ConsumptionPoint(int year, int month, int units, int meterReading) {
    }

    public record Branding(String institutionName, String stampUrl, String bannerUrl,
            String officePhotoUrl, String receiptLogoUrl) {
    }

    public record Dashboard(Branding branding, List<ConsumptionPoint> consumptionTrend,
            BigDecimal averageMonthlyUnits, int totalUnits, int highestUnits,
            int lowestUnits, ConsumptionPoint latestReading) {
    }

    public record StatementRow(String rowType, Long receiptId, String receiptNumber,
            String paymentDate, Long chargeId, String chargeType, String chargeName,
            BigDecimal amount, BigDecimal balanceAfterPayment) {
    }

    public record Statement(int page, int size, long totalReceipts, int totalPages,
            boolean hasNext, List<StatementRow> rows) {
    }

}

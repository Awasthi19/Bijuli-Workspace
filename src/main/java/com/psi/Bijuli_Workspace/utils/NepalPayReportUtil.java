package com.psi.Bijuli_Workspace.utils;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;

import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;
import com.psi.Bijuli_Workspace.dto.nepalpay.SingleTransactionQueryDto;
import com.psi.Bijuli_Workspace.dto.nepalpay.TransactionReportResponseDto;
import com.psi.Bijuli_Workspace.model.CustomerQR;
import com.psi.Bijuli_Workspace.repository.CustomerQRRepository;
import com.psi.Bijuli_Workspace.service.PaymentService;

public class NepalPayReportUtil {

    private static final String REPORT_API_ENDPOINT = "/nQR/v1/merchanttxnreport";

    private NepalPayReportUtil() {
        // Prevent instantiation
    }

    public static TransactionReportResponseDto getSingleTransactionReport(
            String requestId,
            String tenant,
            RestClient restClient,
            NepalPayConfigurationProperties nepalPayConfig,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) throws JsonProcessingException {

        SingleTransactionQueryDto queryDto = new SingleTransactionQueryDto();
        queryDto.setValidationTraceId(requestId);
        queryDto.setMerchantId(nepalPayConfig.getMerchant().getMerchantId());
        queryDto.setAcquirerId(nepalPayConfig.getMerchant().getAcquirerId());

        TransactionReportResponseDto response = restClient.post()
                .uri(REPORT_API_ENDPOINT)
                .body(queryDto)
                .retrieve()
                .body(TransactionReportResponseDto.class);

        if (response != null && "SUCCESS".equalsIgnoreCase(response.getResponseStatus())) {
            handleSuccessfulTransaction(requestId, customerQRRepository, paymentService);
        }

        return response;
    }

    private static void handleSuccessfulTransaction(
            String validationTraceId,
            CustomerQRRepository customerQRRepository,
            PaymentService paymentService) throws JsonProcessingException {

        Optional<CustomerQR> optionalCustomerQR = customerQRRepository
                .findByValidationTraceIdAndStatus(validationTraceId, CustomerQR.QRStatus.UNPAID);

        if (optionalCustomerQR.isEmpty()) {
            return;
        }

        CustomerQR customerQR = optionalCustomerQR.get();
        customerQR.setStatus(CustomerQR.QRStatus.PAID);
        customerQRRepository.save(customerQR);

        paymentService.processPaymentIdempotent(
                "NEPALPAY-" + validationTraceId,
                "/nepalpay/confirm/" + validationTraceId,
                customerQR.getCustomerId(),
                BigDecimal.valueOf(customerQR.getAmount()),
                "ONLINE",
                "NEPALPAY");
    }
}

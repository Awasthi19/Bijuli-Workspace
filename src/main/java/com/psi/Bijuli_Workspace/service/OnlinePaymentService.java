package com.psi.Bijuli_Workspace.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.dto.PaidBillDTO;
import com.psi.Bijuli_Workspace.dto.PaymentDetailsForOnlinePaymentForKhalti;
import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.Customer;
import com.psi.Bijuli_Workspace.model.IdempotencyKey;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.repository.ChargePaymentRepository;
import com.psi.Bijuli_Workspace.repository.ChargeRepository;
import com.psi.Bijuli_Workspace.repository.CustomerRepository;
import com.psi.Bijuli_Workspace.repository.IdempotencyKeyRepository;
import com.psi.Bijuli_Workspace.service.OnlinePaymentService.ReceiptNotFoundException;
import com.psi.Bijuli_Workspace.utils.LedgerUtils;

@Service
public class OnlinePaymentService {

    @Autowired
    private IdempotencyKeyRepository idempotencyKeyRepository;

    @Autowired
    private ObjectMapper objectMapper;

    // =====================================================
    // EXCEPTION
    // =====================================================

    public static class CustomerNotFoundException extends RuntimeException {
        public CustomerNotFoundException(String message) {
            super(message);
        }
    }

    // =====================================================
    // DEPENDENCIES
    // =====================================================

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChargeRepository chargeRepository;

    @Autowired
    private ChargePaymentRepository chargePaymentRepository;

    @Autowired
    private LedgerUtils ledgerUtils;

    @Autowired
    private PaymentService paymentService;

    // =====================================================
    // LOOKUP
    // =====================================================

    @Transactional(readOnly = true)
    public CustomerLookupDTO lookupCustomer(Long customerId, String tenant) {
        Customer customer = customerRepository.findByCustomerNoNumeric(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with customer number: " + customerId));

        CustomerLookupDTO dto = new CustomerLookupDTO();
        dto.setCustomerId(customer.getId());
        dto.setCustomerNo(customer.getCustomerNo());
        dto.setCustomerName(customer.getCustomersNameEnglish());
        dto.setAddress(customer.getAddressEnglish());
        dto.setMeterSerialNumber(customer.getMeterSerial());
        dto.setCustomerType(customer.getCustomerType().getCustomerTypeName());
        return dto;
    }

    // =====================================================
    // LOOKUP DTO
    // =====================================================

    public static class CustomerLookupDTO {
        private Long customerId;
        private String customerNo;
        private String customerName;
        private String address;
        private String meterSerialNumber;
        private String customerType;

        public Long getCustomerId() {
            return customerId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public String getCustomerNo() {
            return customerNo;
        }

        public void setCustomerNo(String customerNo) {
            this.customerNo = customerNo;
        }

        public String getCustomerName() {
            return customerName;
        }

        public void setCustomerName(String customerName) {
            this.customerName = customerName;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getMeterSerialNumber() {
            return meterSerialNumber;
        }

        public void setMeterSerialNumber(String meterSerialNumber) {
            this.meterSerialNumber = meterSerialNumber;
        }

        public String getCustomerType() {
            return customerType;
        }

        public void setCustomerType(String customerType) {
            this.customerType = customerType;
        }
    }

    // =====================================================
    // RECEIPT
    // =====================================================

    @Transactional(readOnly = true)
    public PaidBillDTO getReceiptByReceiptName(String receiptName, String tenant) {
        try {
            return paymentService.getPaidBillByReceiptName(receiptName);
        } catch (RuntimeException e) {
            throw new ReceiptNotFoundException("Receipt not found: " + receiptName);
        }
    }

    // =====================================================
    // RECEIPT EXCEPTION
    // =====================================================

    public static class ReceiptNotFoundException extends RuntimeException {
        public ReceiptNotFoundException(String message) {
            super(message);
        }
    }

    // =====================================================
    // SHARED HELPERS
    // =====================================================

    private String buildChargeDescription(Charge charge) {
        if (charge instanceof MeterReadingCharge mc) {
            return "Electricity Charge: " + mc.getMonth() + "/" + mc.getYear()
                    + " [" + mc.getConsumptionUnits() + " units]";
        } else if (charge instanceof AdministrativeCharge ac) {
            return "Administrative Charge: " + ac.getDescription();
        }
        return "Charge #" + charge.getId();
    }

    private String buildPenaltyDescription(Charge sourceCharge) {
        if (sourceCharge instanceof MeterReadingCharge mc) {
            return "Penalty Charge: Electricity " + mc.getMonth() + "/"
                    + mc.getYear() + " [" + mc.getConsumptionUnits() + " units]";
        } else if (sourceCharge instanceof AdministrativeCharge ac) {
            return "Penalty Charge: Administrative - " + ac.getDescription();
        }
        return "Penalty Charge #" + sourceCharge.getId();
    }

    // =====================================================
    // KHALTI
    // =====================================================

    @Transactional
    public PaymentDetailsForOnlinePaymentForKhalti getPaymentDetailsForKhalti(Long searchId, String tenant)
            throws JsonProcessingException {

        Customer customer = customerRepository.findByCustomerNoNumeric(searchId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with customer number: " + searchId));

        Long customerId = customer.getId();

        List<Charge> unpaidCharges = chargeRepository
                .findByCustomerIdAndPaidFalseAndCancelledFalseOrderByIdAsc(customerId);

        List<PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail> chargeDetails = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Charge charge : unpaidCharges) {

            BigDecimal totalPaid = chargePaymentRepository.sumPaidAmount(charge.getId());
            BigDecimal unpaidAmount = charge.getAmount().subtract(totalPaid);

            if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0)
                continue;

            String description = buildChargeDescription(charge);

            PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail detail = new PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail();
            detail.setId(String.valueOf(charge.getId()));
            detail.setDescription(description);
            detail.setAmount(unpaidAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
            chargeDetails.add(detail);

            totalAmount = totalAmount.add(unpaidAmount);

            if (charge.isPenaltyApplicable()) {
                BigDecimal penalty = ledgerUtils.calculatePenaltyOnOutstandingAmount(charge);

                if (penalty.compareTo(BigDecimal.ZERO) > 0) {
                    PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail penaltyDetail = new PaymentDetailsForOnlinePaymentForKhalti.ChargeDetail();
                    penaltyDetail.setId("penalty_" + charge.getId());
                    penaltyDetail.setDescription(buildPenaltyDescription(charge));
                    penaltyDetail.setAmount(penalty.setScale(2, RoundingMode.HALF_UP).doubleValue());
                    chargeDetails.add(penaltyDetail);

                    totalAmount = totalAmount.add(penalty);
                }
            }
        }

        PaymentDetailsForOnlinePaymentForKhalti result = new PaymentDetailsForOnlinePaymentForKhalti();
        result.setCustomerId(customerId);
        result.setCustomerNo(customer.getCustomerNo());
        result.setCustomerName(customer.getCustomersNameEnglish());
        result.setAddress(customer.getAddressEnglish());
        result.setMeterSerialNumber(customer.getMeterSerial());
        result.setCustomerType(customer.getCustomerType().getCustomerTypeName());
        result.setBillAmount(totalAmount.setScale(2, RoundingMode.HALF_UP).doubleValue());
        result.setCharges(chargeDetails);

        return result;
    }

    @Transactional
    public PaidBillDTO processKhaltiPayment(
            String idempotencyKey,
            Long customerId,
            BigDecimal amount) throws JsonProcessingException {

        // Verify customer exists before processing
        customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with ID: " + customerId));

        return paymentService.processPaymentIdempotent(
                idempotencyKey,
                "/api/online-payment/khalti/pay",
                customerId,
                amount,
                "KHALTI",
                "WALLET");
    }

    @Transactional(readOnly = true)
    public PaidBillDTO getPaymentStatusByIdempotencyKey(String idempotencyKey) {
        IdempotencyKey record = idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() -> new ReceiptNotFoundException(
                        "No payment found for idempotency key: " + idempotencyKey));

        if (record.getResponseBody() == null) {
            throw new IllegalStateException("Payment is still in progress");
        }

        // Check if it was a failed payment (non-200 status)
        if (record.getResponseStatus() != 200) {
            throw new ReceiptNotFoundException(
                    "Payment failed for idempotency key: " + idempotencyKey);
        }

        try {
            return objectMapper.readValue(record.getResponseBody(), PaidBillDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse payment response", e);
        }
    }

    // =====================================================
    // Add similar endpoints for other payment gateways following the same pattern
    // =====================================================

}
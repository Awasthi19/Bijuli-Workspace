package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.model.CbmsCredential;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.Vat;
import com.psi.Bijuli_Workspace.repository.VatRepository;
import com.psi.Bijuli_Workspace.utils.BSDate;
import com.psi.Bijuli_Workspace.utils.BSDateConverter;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CbmsClient {
    private static final Pattern CBMS_CODE_PATTERN =
            Pattern.compile("(?<!\\d)(100|101|102|103|104|105|200)(?!\\d)");
    private final CbmsCredentialService credentials;
    private final VatRepository vatRepository;

    public CbmsClient(CbmsCredentialService credentials, VatRepository vatRepository) {
        this.credentials = credentials;
        this.vatRepository = vatRepository;
    }

    public CbmsResponse postBill(MeterReadingCharge charge) {
        CbmsCredential credential = credentials.getActive();
        Map<String, Object> payload = billPayload(charge, credential, false, null);
        return post(credential, "/api/bill", payload);
    }

    public CbmsResponse postBillReturn(MeterReadingCharge original, String creditNoteNumber,
            String reason, String creditNoteDate) {
        CbmsCredential credential = credentials.getActive();
        Map<String, Object> payload = billPayload(original, credential, true,
                Map.of("credit_note_number", creditNoteNumber,
                        "reason_for_return", reason,
                        "credit_note_date", creditNoteDate));
        return post(credential, "/api/billreturn", payload);
    }

    private CbmsResponse post(CbmsCredential credential, String path, Map<String, Object> payload) {
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Duration.ofSeconds(5));
            factory.setReadTimeout(Duration.ofSeconds(15));
            ResponseEntity<String> response = RestClient.builder()
                    .baseUrl(credential.getBaseUrl())
                    .requestFactory(factory)
                    .build()
                    .post().uri(path).body(payload).retrieve().toEntity(String.class);
            return toResponse(response.getStatusCode().value(), response.getBody());
        } catch (RestClientResponseException e) {
            return toResponse(e.getStatusCode().value(), e.getResponseBodyAsString());
        } catch (Exception e) {
            return new CbmsResponse(false, "NETWORK_ERROR", truncate(e.getMessage()));
        }
    }

    /** CBMS returns its business result as a body code; HTTP 200 alone is not success. */
    private CbmsResponse toResponse(int httpStatus, String responseBody) {
        String body = responseBody == null ? "" : responseBody.trim();
        Matcher matcher = CBMS_CODE_PATTERN.matcher(body);
        String cbmsCode = matcher.find()
                ? matcher.group(1)
                : httpStatus >= 400 ? "HTTP_" + httpStatus : "MALFORMED_RESPONSE";
        boolean success = httpStatus >= 200 && httpStatus < 300 && "200".equals(cbmsCode);
        String message = body.isBlank() ? "CBMS returned no response code" : body;
        return new CbmsResponse(success, cbmsCode, truncate(message));
    }

    private Map<String, Object> billPayload(MeterReadingCharge charge, CbmsCredential credential,
            boolean returnPayload, Map<String, Object> extra) {
        Vat vat = vatRepository.findByChargeId(charge.getId()).orElse(null);
        BigDecimal total = money(charge.getAmount());
        BigDecimal taxable = vat == null ? BigDecimal.ZERO : money(vat.getTaxableAmount());
        BigDecimal vatAmount = vat == null ? BigDecimal.ZERO : money(vat.getVatAmount());
        BSDate date = charge.getUploadDate() == null
                ? new BSDate(1, charge.getMonth(), charge.getYear())
                : BSDateConverter.convertToBS(charge.getUploadDate().getYear(), charge.getUploadDate().getMonthValue(), charge.getUploadDate().getDayOfMonth());
        String dateText = String.format("%04d.%02d.%02d", date.getBsYear(), date.getBsMonth(), date.getBsDay());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("username", credential.getUsername());
        payload.put("password", credential.getPassword());
        payload.put("seller_pan", credential.getPan());
        // The current CBMS endpoint deserializes buyer_pan as Nullable<Decimal>.
        // Sending a Java String (including an empty string) produces HTTP 400.
        payload.put("buyer_pan", numericBuyerPan(charge.getCustomer().getPanNumber()));
        payload.put("buyer_name", blank(charge.getCustomer().getCustomersNameEnglish()) ? "" : charge.getCustomer().getCustomersNameEnglish());
        payload.put("fiscal_year", String.format("%04d.%03d", charge.getYear(), (charge.getYear() + 1) % 1000));
        payload.put("invoice_number", charge.getInvoiceNumber());
        if (returnPayload) {
            payload.remove("invoice_number");
            payload.put("ref_invoice_number", charge.getInvoiceNumber());
        }
        if (!returnPayload) payload.put("invoice_date", dateText);
        payload.put("total_sales", total);
        payload.put("taxable_sales_vat", taxable);
        payload.put("vat", vatAmount);
        payload.put("excisable_amount", BigDecimal.ZERO);
        payload.put("excise", BigDecimal.ZERO);
        payload.put("taxable_sales_hst", BigDecimal.ZERO);
        payload.put("hst", BigDecimal.ZERO);
        payload.put("amount_for_esf", BigDecimal.ZERO);
        payload.put("esf", BigDecimal.ZERO);
        payload.put("export_sales", BigDecimal.ZERO);
        payload.put("tax_exempted_sales", total.subtract(taxable).subtract(vatAmount).max(BigDecimal.ZERO));
        payload.put("isrealtime", true);
        payload.put("datetimeClient", LocalDateTime.now().toString());
        if (extra != null) payload.putAll(extra);
        return payload;
    }

    private BigDecimal money(BigDecimal value) { return value == null ? BigDecimal.ZERO : value.setScale(2); }
    static BigDecimal numericBuyerPan(String panNumber) {
        if (blank(panNumber)) return null;
        String normalized = panNumber.trim();
        if (!normalized.matches("\\d+")) {
            throw new IllegalArgumentException("Customer PAN must contain only digits before it can be synchronized with CBMS");
        }
        return new BigDecimal(normalized);
    }
    private String truncate(String value) { return value == null ? "" : value.substring(0, Math.min(2000, value.length())); }
    private static boolean blank(String value) { return value == null || value.isBlank(); }

    public record CbmsResponse(boolean success, String code, String message) { }
}

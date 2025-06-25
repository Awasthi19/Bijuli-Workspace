package com.psi.Bijuli_Workspace.service;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

import org.springframework.stereotype.Service;

@Service
public class QrTokenService {

    private final PrivateKey privateKey;

    public QrTokenService(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public String generateQrToken(String acquirerId, String merchantId, int merchantCategoryCode,
                                  int transactionCurrency, String transactionAmount,
                                  String billNumber, String userId) throws Exception {

        String tokenString = String.format("%s,%s,%d,%d,%s,%s,%s",
                acquirerId, merchantId, merchantCategoryCode, transactionCurrency,
                transactionAmount, billNumber, userId);

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(tokenString.getBytes(StandardCharsets.UTF_8));

        byte[] signedBytes = signature.sign();

        return Base64.getEncoder().encodeToString(signedBytes);
    }
}

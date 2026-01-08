package com.psi.Bijuli_Workspace.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.config.NepalPayConfigurationProperties;

import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;

@ClientEndpoint
public class NepalPayWebSocketClient {

    private final CountDownLatch latch;
    private final AtomicReference<JsonNode> response;
    private final AtomicReference<String> error;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final NepalPayConfigurationProperties.TenantConfig tenantConfig;

    private final String requestId;

    public NepalPayWebSocketClient(CountDownLatch latch,
            AtomicReference<JsonNode> response,
            AtomicReference<String> error,
            String requestId, NepalPayConfigurationProperties.TenantConfig tenantConfig) {
        this.latch = latch;
        this.response = response;
        this.error = error;
        this.requestId = requestId;
        this.tenantConfig = tenantConfig;
    }

    @OnOpen
    public void onOpen(Session session) {
        try {
            System.out.println("✅ Connection opened");

            // CONNECT frame
            String connectFrame = "CONNECT\naccept-version:1.2\nhost:ws.nepalpay.com.np\n\n\0";
            session.getBasicRemote().sendText(connectFrame);
            System.out.println("🔗 CONNECT frame sent");

            Thread.sleep(1000);

            // SUBSCRIBE frame
            String subscribeFrame = "SUBSCRIBE\nid:sub-0\ndestination:/user/nqrws/check-txn-status\nack:auto\n\n\0";
            session.getBasicRemote().sendText(subscribeFrame);
            System.out.println("📡 SUBSCRIBE frame sent");

            Thread.sleep(1000);

            // String merchantId = nepalPayConfig.getMerchant().getTerminalLabel();
            // String userName = nepalPayConfig.getWebSocket().getUserName();
            // String apiToken = nepalPayConfig.getWebSocket().getEncryptedApiToken();

            String merchantId = tenantConfig.getMerchant().getMerchantId();
            String userName = tenantConfig.getWebSocket().getUserName();
            String apiToken = tenantConfig.getWebSocket().getEncryptedApiToken();

            // Payload
            Map<String, String> payload = new HashMap<>();
            payload.put("merchant_id", merchantId);
            payload.put("request_id", requestId);
            payload.put("username", userName);
            payload.put("api_token", apiToken);

            System.out.println("📦 Payload: " + merchantId + ", " + requestId + ", " + userName + ", " + apiToken);

            String payloadJson = objectMapper.writeValueAsString(payload);

            // SEND frame
            String sendFrame = "SEND\ndestination:/nqrws/check-txn-status\ncontent-type:application/json\n\n" +
                    payloadJson + "\0";

            session.getBasicRemote().sendText(sendFrame);
            System.out.println("📤 SEND frame sent");

        } catch (Exception e) {
            error.set("Error during WebSocket communication: " + e.getMessage());
            latch.countDown();
        }
    }

    @OnMessage
    public void onMessage(String message) {
        try {
            System.out.println("📩 Received: " + message);

            // Skip CONNECTED frame
            if (message.startsWith("CONNECTED")) {
                System.out.println("ℹ️ Skipping CONNECTED frame");
                return;
            }

            // Parse the message to check for JSON content
            if (message.startsWith("MESSAGE")) {
                // Extract JSON payload from MESSAGE frame
                String jsonPayload = message.substring(message.indexOf("\n\n") + 2, message.length() - 1);
                JsonNode jsonNode = objectMapper.readTree(jsonPayload);

                // Check if the message contains the desired status
                if (jsonNode.has("status")) {
                    String status = jsonNode.get("status").asText();
                    // Only process COMPLETED or FAILED statuses
                    if ("COMPLETED".equals(status) || "FAILED".equals(status)) {
                        response.set(jsonNode);
                        latch.countDown();
                    } else if ("ENTR".equals(status) || "PARSED".equals(status)) {
                        System.out.println(
                                "ℹ️ Skipping message with status: " + status + ", waiting for COMPLETED or FAILED");
                    } else {
                        System.out.println("ℹ️ Received message with unknown status: " + status
                                + ", waiting for COMPLETED or FAILED");
                    }
                } else {
                    System.out.println("ℹ️ Received message without status, continuing to wait");
                }
            }

        } catch (Exception e) {
            System.out.println("❌ Error parsing message: " + e.getMessage());
            error.set("Error parsing message: " + e.getMessage());
            latch.countDown();
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        System.out.println("❌ WebSocket error: " + throwable.getMessage());
        error.set("WebSocket error: " + throwable.getMessage());
        latch.countDown();
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("🔌 Connection closed: " + closeReason.getReasonPhrase());
        if (response.get() == null && error.get() == null) {
            error.set("Connection closed without receiving expected status");
            latch.countDown();
        }
    }
}
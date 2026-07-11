package com.psi.Bijuli_Workspace.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.dto.LoginResponse;
import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.repository.UserRepository;
import com.psi.Bijuli_Workspace.utils.JwtUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class TenantLoginService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TenantProperties tenantProperties;

    @Autowired
    private HttpServletRequest request;

    @PersistenceContext
    private EntityManager entityManager;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(1))
            .build();

    @Transactional(noRollbackFor = { UsernameNotFoundException.class, BadCredentialsException.class })
    public LoginResponse loginAcrossTenants(String username, String password) {

        Object[] rawResult = userRepository.findByUsernameAcrossAllTenants(username)
                .orElseThrow(() -> {
                    return new UsernameNotFoundException("Invalid username or password");
                });

        Object[] userData;
        if (rawResult.length == 1 && rawResult[0] instanceof Object[]) {
            userData = (Object[]) rawResult[0];
        } else {
            userData = rawResult;
        }

        if (userData.length < 5) {
            throw new IllegalStateException("Invalid user lookup result");
        }

        String branchId = (String) userData[4];

        User user = new User();
        user.setUsername((String) userData[0]);
        user.setPassword((String) userData[1]);
        user.setTitle((String) userData[2]);
        user.setPhoto((String) userData[3]);
        user.setBranchId(branchId);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            logLoginAttempt(branchId, username, "Login failed: invalid username or password");
            throw new BadCredentialsException("Invalid username or password");
        }

        logLoginAttempt(branchId, user.getUsername(), buildSuccessfulLoginMessage());

        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        LoginResponse response = new LoginResponse();
        response.setUsername(user.getUsername());
        response.setTitle(user.getTitle());
        response.setPhoto(user.getPhoto());
        response.setToken(jwtUtil.generateTenantToken(
                user.getId(),
                user.getUsername(),
                user.getBranchId()));
        return response;
    }

    private void logLoginAttempt(String tenantSchema, String username, String value) {
        if (!isSafeSchemaIdentifier(tenantSchema) || !tenantProperties.isValidTenant(tenantSchema)) {
            throw new IllegalArgumentException("Invalid tenant schema for activity log: " + tenantSchema);
        }

        entityManager.createNativeQuery(
                "INSERT INTO " + tenantSchema + ".activity_log (username, customer_no, action, value, timestamp) "
                        + "VALUES (:username, NULL, NULL, :value, :timestamp)")
                .setParameter("username", username)
                .setParameter("value", value)
                .setParameter("timestamp", LocalDateTime.now())
                .executeUpdate();
    }

    private String buildSuccessfulLoginMessage() {
        String ipAddress = resolveClientIp();
        return "Logged in successfully from " + resolveBrowser(request.getHeader("User-Agent"))
                + " on " + resolveDevice(request.getHeader("User-Agent"))
                + ". IP: " + ipAddress
                + ". Location: " + resolveLocation(ipAddress);
    }

    private String resolveClientIp() {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }

    private String resolveBrowser(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return "unknown browser";
        }

        String normalized = userAgent.toLowerCase(Locale.ROOT);
        if (normalized.contains("edg/")) {
            return "Edge";
        }
        if (normalized.contains("chrome/")) {
            return "Chrome";
        }
        if (normalized.contains("firefox/")) {
            return "Firefox";
        }
        if (normalized.contains("safari/")) {
            return "Safari";
        }
        return "browser";
    }

    private String resolveDevice(String userAgent) {
        if (userAgent == null || userAgent.isBlank()) {
            return "unknown device";
        }

        String normalized = userAgent.toLowerCase(Locale.ROOT);
        if (normalized.contains("mobile") || normalized.contains("android") || normalized.contains("iphone")) {
            return "mobile device";
        }
        if (normalized.contains("ipad") || normalized.contains("tablet")) {
            return "tablet";
        }
        if (normalized.contains("windows")) {
            return "Windows device";
        }
        if (normalized.contains("mac os")) {
            return "Mac device";
        }
        if (normalized.contains("linux")) {
            return "Linux device";
        }
        return "device";
    }

    private String resolveLocation(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank() || isLocalIp(ipAddress)) {
            return "local network";
        }

        try {
            HttpRequest locationRequest = HttpRequest.newBuilder()
                    .uri(URI.create("http://ip-api.com/line/" + ipAddress + "?fields=status,country,regionName,city"))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(locationRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200 || response.body() == null) {
                return "unknown location";
            }

            String[] lines = response.body().split("\\R");
            if (lines.length < 4 || !"success".equalsIgnoreCase(lines[0])) {
                return "unknown location";
            }

            return String.join(", ", lines[3], lines[2], lines[1]);
        } catch (Exception e) {
            return "unknown location";
        }
    }

    private boolean isLocalIp(String ipAddress) {
        return ipAddress.equals("127.0.0.1")
                || ipAddress.equals("0:0:0:0:0:0:0:1")
                || ipAddress.equals("::1")
                || ipAddress.startsWith("10.")
                || ipAddress.startsWith("192.168.")
                || ipAddress.matches("^172\\.(1[6-9]|2\\d|3[0-1])\\..*");
    }

    private boolean isSafeSchemaIdentifier(String schema) {
        return schema != null && schema.matches("[A-Za-z_][A-Za-z0-9_]*");
    }

}

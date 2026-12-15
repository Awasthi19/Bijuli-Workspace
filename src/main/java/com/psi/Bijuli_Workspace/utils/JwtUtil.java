package com.psi.Bijuli_Workspace.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {

    public static final long CUSTOMER_TOKEN_TTL_SECONDS = 3600;

    private String SECRET_KEY = "xJExMjM0NWZkYjYwZTJlN2JhY2FkOTBlMTZlOGZkYmI4ZDZlMWEyMjRhNjJhMjdhMWE3ZTZhZjIzMTMyZDJjOTI0ODI="; // Use a strong, secure key

    // Generate JWT token with userId and username
    public String generateToken(Long userId, String username, String branchId) {
        return generateTenantToken(userId, username, branchId);
    }

    public String generateTenantToken(Long userId, String username, String branchId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("branchId", branchId); // Add branchId to claims
        claims.put("scope", "TENANT_USER");
        return buildToken(username, claims);
    }

    public String generatePlatformAdminToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("scope", "PLATFORM_ADMIN");
        return buildToken(username, claims);
    }

    public String generateCustomerToken(Long customerId, String tenant) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", customerId);
        claims.put("branchId", tenant);
        claims.put("scope", "CUSTOMER");
        return Jwts.builder()
                .setClaims(claims)
                .setSubject("customer:" + customerId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + CUSTOMER_TOKEN_TTL_SECONDS * 1000))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    private String buildToken(String username, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // Extract username from token
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extract userId from token
    public Long extractUserId(String token) {
        Number id = extractAllClaims(token).get("userId", Number.class);
        return id == null ? null : id.longValue();
    }

    public String extractBranchId(String token) {
        return extractAllClaims(token).get("branchId", String.class);
    }

    public String extractScope(String token) {
        return extractAllClaims(token).get("scope", String.class);
    }

    // Extract all claims from token
    private Claims extractAllClaims(String token) {
        return Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
    }

    // Validate token (checks if token is well-formed and signed correctly)
    public boolean validateToken(String token) {
        try {
            extractAllClaims(token); // Will throw an exception if token is invalid
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

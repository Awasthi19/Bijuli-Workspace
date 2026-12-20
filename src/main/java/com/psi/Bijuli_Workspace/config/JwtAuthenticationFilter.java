package com.psi.Bijuli_Workspace.config;

import java.io.IOException;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.JwtUtil;
import com.psi.Bijuli_Workspace.customerportal.CustomerPrincipal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TenantProperties tenantProperties;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        TenantContext.clear();
        try {
            filterRequest(request, response, filterChain);
        } finally {
            TenantContext.clear();
        }
    }

    private void filterRequest(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");

        // The public login must use only the tenant supplied in its request body.
        if ("/api/customer/auth/login".equals(request.getServletPath())) {
            filterChain.doFilter(request, response);
            return;
        }

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String tenant = jwtUtil.extractBranchId(token);
                String scope = jwtUtil.extractScope(token);

                // Customer credentials must never authenticate an admin API request.
                if ("CUSTOMER".equals(scope)
                        && !request.getServletPath().startsWith("/api/customer/")
                        && !"/api/charges/bill".equals(request.getServletPath())) {
                    filterChain.doFilter(request, response);
                    return;
                }

                if (tenant != null) {
                    if (!isValidTenant(tenant)) {
                        throw new RuntimeException("Invalid tenant: " + tenant);
                    }
                    TenantContext.setTenant(tenant);
                }

                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    Object principal;
                    java.util.Collection<SimpleGrantedAuthority> authorities;
                    if ("CUSTOMER".equals(scope)) {
                        Long customerId = jwtUtil.extractUserId(token);
                        if (customerId == null || tenant == null) {
                            filterChain.doFilter(request, response);
                            return;
                        }
                        principal = new CustomerPrincipal(customerId, tenant);
                        authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
                    } else {
                        authorities = "PLATFORM_ADMIN".equals(scope)
                                ? Collections.singletonList(new SimpleGrantedAuthority("ROLE_PLATFORM_ADMIN"))
                                : Collections.emptyList();
                        principal = new User(username, "", authorities);
                    }

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            principal, null, authorities);

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isValidTenant(String tenant) {
        return tenantProperties.isValidTenant(tenant);
    }
}

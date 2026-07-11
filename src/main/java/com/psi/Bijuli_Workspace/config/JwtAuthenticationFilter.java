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

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String tenant = jwtUtil.extractBranchId(token);
                String scope = jwtUtil.extractScope(token);

                if (tenant != null) {
                    if (!isValidTenant(tenant)) {
                        throw new RuntimeException("Invalid tenant: " + tenant);
                    }
                    TenantContext.setTenant(tenant);
                }

                if (username != null &&
                        SecurityContextHolder.getContext().getAuthentication() == null) {

                    User userDetails = new User(
                            username,
                            "",
                            "PLATFORM_ADMIN".equals(scope)
                                    ? Collections.singletonList(new SimpleGrantedAuthority("ROLE_PLATFORM_ADMIN"))
                                    : Collections.emptyList());

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());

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

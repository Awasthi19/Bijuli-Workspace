package com.psi.Bijuli_Workspace.platform.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.psi.Bijuli_Workspace.dto.LoginResponse;
import com.psi.Bijuli_Workspace.platform.model.PlatformSuperAdmin;
import com.psi.Bijuli_Workspace.platform.repository.PlatformSuperAdminRepository;
import com.psi.Bijuli_Workspace.utils.JwtUtil;

@Service
public class PlatformAuthService {

    private final PlatformSuperAdminRepository platformSuperAdminRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public PlatformAuthService(
            PlatformSuperAdminRepository platformSuperAdminRepository,
            BCryptPasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {
        this.platformSuperAdminRepository = platformSuperAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(String username, String password) {
        PlatformSuperAdmin admin = platformSuperAdminRepository.findActiveByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        LoginResponse response = new LoginResponse();
        response.setUsername(admin.getUsername());
        response.setTitle(admin.getDisplayName());
        response.setPhoto(null);
        response.setToken(jwtUtil.generatePlatformAdminToken(admin.getId(), admin.getUsername()));
        return response;
    }
}

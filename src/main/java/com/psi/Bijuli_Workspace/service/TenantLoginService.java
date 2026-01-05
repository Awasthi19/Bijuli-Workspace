package com.psi.Bijuli_Workspace.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.psi.Bijuli_Workspace.dto.LoginResponse;
import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.repository.UserRepository;
import com.psi.Bijuli_Workspace.utils.JwtUtil;

@Service
public class TenantLoginService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public LoginResponse loginAcrossTenants(String username, String password) {

        System.out.println("Attempting login for username: " + username);
        System.out.println("Encoded password for comparison: " + passwordEncoder.encode(password));

        Object[] rawResult = userRepository.findByUsernameAcrossAllTenants(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (rawResult.length > 1) {
            throw new IllegalStateException(
                    "Expected single result but got " + rawResult.length);
        }

        Object[] userData;
        if (rawResult.length == 1 && rawResult[0] instanceof Object[]) {
            userData = (Object[]) rawResult[0];
        } else {
            userData = rawResult;
        }

        String branchId = (String) userData[4];

        User user = new User();
        user.setUsername((String) userData[0]);
        user.setPassword((String) userData[1]);
        user.setTitle((String) userData[2]);
        user.setPhoto((String) userData[3]);
        user.setBranchId(branchId);

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return buildLoginResponse(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        LoginResponse response = new LoginResponse();
        response.setUsername(user.getUsername());
        response.setTitle(user.getTitle());
        response.setPhoto(user.getPhoto());
        response.setToken(jwtUtil.generateToken(
                user.getId(),
                user.getUsername(),
                user.getBranchId()));
        return response;
    }

}
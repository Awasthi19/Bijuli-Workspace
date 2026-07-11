package com.psi.Bijuli_Workspace.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.psi.Bijuli_Workspace.dto.LoginRequest;
import com.psi.Bijuli_Workspace.dto.LoginResponse;
import com.psi.Bijuli_Workspace.dto.UserProfileResponse;
import com.psi.Bijuli_Workspace.dto.UserProfileUpdateRequest;
import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.service.TenantLoginService;
import com.psi.Bijuli_Workspace.service.UserService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private TenantLoginService tenantLoginService;

    @PostMapping(value = "/signup", consumes = "multipart/form-data")
    public ResponseEntity<?> signup(
            @RequestPart("user") String userJson,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            User user = objectMapper.readValue(userJson, User.class);

            if (user.getBranchId() == null) {
                return ResponseEntity.badRequest().body("Branch ID is required");
            }
            if (user.getUsername() == null || user.getPassword() == null) {
                return ResponseEntity.badRequest().body("Username and password are required");
            }

            TenantContext.setTenant(user.getBranchId());
            String token = userService.signup(user, photoFile);
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = tenantLoginService.loginAcrossTenants(
                    request.getUsername(),
                    request.getPassword());

            return ResponseEntity.ok(response);
        } catch (UsernameNotFoundException | BadCredentialsException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        String username = getAuthenticatedUsername();
        try {
            UserProfileResponse response = userService.getUserProfile(username);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateCurrentUser(@RequestBody UserProfileUpdateRequest request) {
        String username = getAuthenticatedUsername();
        try {
            UserProfileResponse response = userService.updateUserProfile(username, request);
            ActivityLogger.log("", null, username, "Updated User Profile");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping(value = "/me/photo", consumes = "multipart/form-data")
    public ResponseEntity<?> updateCurrentUserPhoto(
            @RequestPart("photo") MultipartFile photoFile) {
        String username = getAuthenticatedUsername();
        try {
            UserProfileResponse response = userService.updateUserPhoto(username, photoFile);
            ActivityLogger.log("", null, username, "Updated User Photo");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody PasswordChangeRequest request) {
        String userId = getAuthenticatedUsername();
        try {
            userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
            ActivityLogger.log(
                    "",
                    null,
                    userId,
                    "Changed Password : ");
            return ResponseEntity.ok("Password changed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private String getAuthenticatedUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    // DTO for password change request
    private static class PasswordChangeRequest {
        private String oldPassword;
        private String newPassword;

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}

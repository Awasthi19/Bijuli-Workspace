package com.psi.Bijuli_Workspace.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.dto.LoginResponse;
import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.service.UserService;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;
import org.springframework.web.bind.annotation.RequestPart;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping(value = "/signup",consumes = "multipart/form-data")
    public ResponseEntity<?> signup(
            @RequestPart("user")  User user,
            @RequestPart(value = "photo", required = false) MultipartFile photoFile) {
        try {
            // Validate branchId
            if (user.getBranchId() == null) {
                return ResponseEntity.badRequest().body("Branch ID is required");
            }
            if (user.getUsername() == null || user.getPassword() == null) {
                return ResponseEntity.badRequest().body("Username and password are required");
            }

            // Set TenantContext
            TenantContext.setTenant(user.getBranchId());

            // Call signup service with user and photo file
            String token = userService.signup(user, photoFile);
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } finally {
            // Clear TenantContext
            TenantContext.clear();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        try {
            LoginResponse response = userService.loginInTenants(user.getUsername(), user.getPassword());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody PasswordChangeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName(); // Get the logged-in user's ID
        try {
            userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
            ActivityLogger.log(
                    "",
                    null,
                    userId,
                    "Changed Password : "
                    );
            return ResponseEntity.ok("Password changed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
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

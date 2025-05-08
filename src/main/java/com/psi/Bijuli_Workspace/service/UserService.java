package com.psi.Bijuli_Workspace.service;

import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.repository.UserRepository;
import com.psi.Bijuli_Workspace.tenant.TenantContext;
import com.psi.Bijuli_Workspace.utils.ActivityLogger;
import com.psi.Bijuli_Workspace.utils.JwtUtil;
import com.psi.Bijuli_Workspace.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private final List<String> tenantIds = Arrays.asList("tenant1", "tenant2");

    // Checks if username exists in current single database
    @Transactional(readOnly = true)
    public void checkUsernameUniqueness(String username) throws Exception {
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            throw new Exception("Username already exists");
        }
    }

    public String signup(User user, MultipartFile photoFile) throws Exception {
        checkUsernameUniqueness(user.getUsername());
        return saveUser(user, photoFile);
    }

    @Transactional
    private String saveUser(User user, MultipartFile photoFile) throws Exception {
        // Validate required fields
        if (user.getUsername() == null || user.getPassword() == null) {
            throw new Exception("Username and password are required");
        }
        if (user.getBranchId() == null || !tenantIds.contains(user.getBranchId())) {
            throw new Exception("Invalid or missing branch ID");
        }

        // Handle image upload
        String photoPath = null;
        if (photoFile != null && !photoFile.isEmpty()) {
            // Validate file type (e.g., JPEG, PNG)
            String contentType = photoFile.getContentType();
            if (!List.of("image/jpeg", "image/png").contains(contentType)) {
                throw new Exception("Only JPEG or PNG images are allowed");
            }

            // Create uploads directory if it doesn't exist
            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Determine file extension based on content type
            String extension = contentType.equals("image/jpeg") ? ".jpeg" : ".png";

            // Generate unique file name with extension
            String fileName = user.getUsername() + extension;
            Path filePath = uploadPath.resolve(fileName);
            // Save file
            Files.copy(photoFile.getInputStream(), filePath);
            photoPath = "uploads/" + fileName;
            user.setPhoto(photoPath);
        }

        // Encode the password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Save user
        User savedUser = userRepository.save(user);

        // Generate JWT token
        return jwtUtil.generateToken(savedUser.getId(), savedUser.getUsername(), savedUser.getBranchId());
    }

    public String getUserProfile(String username) throws Exception {
        Optional<User> user = userRepository.findByUsername(username);
        if (!user.isPresent()) {
            throw new Exception("User not found");
        }
        return user.get().getPhoto();
    }

    public void changePassword(String userId, String oldPassword, String newPassword) throws Exception {
        Optional<User> user = userRepository.findByUsername(userId);
        if (!user.isPresent()) {
            throw new Exception("User not found");
        }

        if (!passwordEncoder.matches(oldPassword, user.get().getPassword())) {
            throw new Exception("Incorrect old password");
        }

        user.get().setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user.get());
    }

    public LoginResponse loginInTenants(String username, String password) throws Exception {
        Optional<LoginResponse> loginResult = tenantIds.stream()
            .map(tenantId -> {
                TenantContext.setTenant(tenantId);
                try {
                    Optional<User> user = userRepository.findByUsername(username);
                    if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
                        String token = jwtUtil.generateToken(user.get().getId(), username, user.get().getBranchId());
    
                        LoginResponse response = new LoginResponse();
                        response.setUsername(user.get().getUsername());
                        response.setTitle(user.get().getTitle());
                        response.setPhoto(user.get().getPhoto());
                        response.setToken(token);
    
                        ActivityLogger.log(null, null, username + " Logged In ", "");
                        return Optional.of(response);
                    }
                } finally {
                    TenantContext.clear();
                }
                return Optional.<LoginResponse>empty();
            })
            .filter(Optional::isPresent)
            .map(Optional::get)
            .findFirst();
    
        if (loginResult.isPresent()) {
            return loginResult.get();
        } else {
            ActivityLogger.log(null, null, username + " Log in Failed ", "");
            throw new Exception("Invalid credentials across all tenants");
        }
    }
    

}
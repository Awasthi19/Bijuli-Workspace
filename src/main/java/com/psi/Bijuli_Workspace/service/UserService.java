package com.psi.Bijuli_Workspace.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.psi.Bijuli_Workspace.config.TenantProperties;
import com.psi.Bijuli_Workspace.dto.UserProfileResponse;
import com.psi.Bijuli_Workspace.dto.UserProfileUpdateRequest;
import com.psi.Bijuli_Workspace.model.User;
import com.psi.Bijuli_Workspace.repository.UserRepository;
import com.psi.Bijuli_Workspace.utils.JwtUtil;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TenantProperties tenantProperties;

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
        if (user.getBranchId() == null || !tenantProperties.isValidTenant(user.getBranchId())) {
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

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(String username) throws Exception {
        User user = getUserByUsername(username);
        return mapToProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateUserProfile(String username, UserProfileUpdateRequest request) throws Exception {
        User user = getUserByUsername(username);
        user.setTitle(request.getTitle());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        User savedUser = userRepository.save(user);
        return mapToProfileResponse(savedUser);
    }

    @Transactional
    public UserProfileResponse updateUserPhoto(String username, MultipartFile photoFile) throws Exception {
        User user = getUserByUsername(username);

        if (photoFile == null || photoFile.isEmpty()) {
            throw new Exception("Photo file is required");
        }

        user.setPhoto(storePhoto(photoFile, username));
        User savedUser = userRepository.save(user);
        return mapToProfileResponse(savedUser);
    }

    public void changePassword(String userId, String oldPassword, String newPassword) throws Exception {
        User user = getUserByUsername(userId);

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new Exception("Incorrect old password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private User getUserByUsername(String username) throws Exception {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("User not found"));
    }

    private UserProfileResponse mapToProfileResponse(User user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setTitle(user.getTitle());
        response.setEmail(user.getEmail());
        response.setMobile(user.getMobile());
        response.setPhoto(user.getPhoto());
        return response;
    }

    private String storePhoto(MultipartFile photoFile, String username) throws Exception {
        String contentType = photoFile.getContentType();
        if (!List.of("image/jpeg", "image/png").contains(contentType)) {
            throw new Exception("Only JPEG or PNG images are allowed");
        }

        Path uploadPath = Paths.get("uploads");
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String extension = contentType.equals("image/jpeg") ? ".jpeg" : ".png";
        String fileName = username + extension;
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(photoFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return "uploads/" + fileName;
    }

}

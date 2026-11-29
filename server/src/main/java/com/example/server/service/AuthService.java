package com.example.server.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.server.model.LoginRequest;
import com.example.server.model.LoginResponse;
import com.example.server.model.User;
import com.example.server.model.UserAccountRequest;
import com.example.server.repository.UserRepository;

@Service
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        User user = userRepository.findByUsername(request.getUsername().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.getPasswordHash().equals(hash(request.getPassword()))) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        return new LoginResponse(user);
    }

    public User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User account was not found"));
    }

    public void createDemoUser(String username, String password, String displayName, String role, String branch) {
        if (userRepository.findByUsername(username).isEmpty()) {
            userRepository.save(new User(username, hash(password), displayName, role, branch));
        }
    }

    public LoginResponse createUser(UserAccountRequest request) {
        validateAccount(request);

        if (userRepository.findByUsername(request.getUsername().trim()).isPresent()) {
            throw new IllegalArgumentException("Username is already in use");
        }

        User user = new User(
                request.getUsername().trim(),
                hash(request.getPassword()),
                request.getDisplayName().trim(),
                request.getRole(),
                request.getBranch()
        );
        return new LoginResponse(userRepository.save(user));
    }

    public LoginResponse updateUser(Long id, UserAccountRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User account was not found"));

        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            String trimmedUsername = request.getUsername().trim();
            if (!trimmedUsername.equalsIgnoreCase(user.getUsername())
                    && userRepository.findByUsername(trimmedUsername).isPresent()) {
                throw new IllegalArgumentException("Username is already in use");
            }
            user.setUsername(trimmedUsername);
        }

        if (request.getDisplayName() != null && !request.getDisplayName().isBlank()) {
            user.setDisplayName(request.getDisplayName().trim());
        }

        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(request.getRole());
        }

        if (request.getBranch() != null && !request.getBranch().isBlank()) {
            user.setBranch(request.getBranch());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(hash(request.getPassword()));
        }

        validateAccountFields(user.getUsername(), user.getDisplayName(), user.getRole(), user.getBranch());
        return new LoginResponse(userRepository.save(user));
    }

    public List<LoginResponse> getUsers() {
        return userRepository.findAll().stream().map(LoginResponse::new).toList();
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User account was not found"));
        if ("admin".equals(user.getUsername())) {
            throw new IllegalArgumentException("The main admin account cannot be deleted");
        }
        userRepository.delete(user);
    }

    private void validateAccount(UserAccountRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getDisplayName() == null || request.getDisplayName().isBlank()) {
            throw new IllegalArgumentException("Username, password, and display name are required");
        }
        validateAccountFields(request.getUsername(), request.getDisplayName(), request.getRole(), request.getBranch());
        if (request.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must contain at least 6 characters");
        }
    }

    private void validateAccountFields(String username, String displayName, String role, String branch) {
        if (username == null || username.isBlank() || displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Username and display name are required");
        }
        if (!java.util.Set.of("ADMIN", "ORDER_MANAGER", "SITE_INSPECTOR", "PRODUCTION_STAFF", "DELIVERY_INSTALLATION_STAFF").contains(role)) {
            throw new IllegalArgumentException("Invalid user role");
        }
        if (!java.util.Set.of("All branches", "Homagama", "Kotte").contains(branch)) {
            throw new IllegalArgumentException("Invalid branch");
        }
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            for (byte item : hash) {
                result.append(String.format("%02x", item));
            }
            return result.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Password hashing is unavailable", exception);
        }
    }
}

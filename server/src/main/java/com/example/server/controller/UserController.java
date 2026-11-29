package com.example.server.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.server.model.LoginResponse;
import com.example.server.model.UserAccountRequest;
import com.example.server.service.AuthService;
import com.example.server.service.CurrentUserService;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AuthService authService;
    private final CurrentUserService currentUserService;

    public UserController(AuthService authService, CurrentUserService currentUserService) {
        this.authService = authService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<LoginResponse> getUsers(HttpSession session) {
        requireAdmin(session);
        return authService.getUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse createUser(
            HttpSession session,
            @RequestBody UserAccountRequest request) {
        requireAdmin(session);
        return authService.createUser(request);
    }

    @PutMapping("/{id}")
    public LoginResponse updateUser(
            HttpSession session,
            @PathVariable Long id,
            @RequestBody UserAccountRequest request) {
        requireAdmin(session);
        return authService.updateUser(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            HttpSession session,
            @PathVariable Long id) {
        requireAdmin(session);
        authService.deleteUser(id);
    }

    private void requireAdmin(HttpSession session) {
        currentUserService.requireRole(currentUserService.requireUser(session), "ADMIN");
    }
}

package com.example.server.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.server.model.User;
import com.example.server.config.RoleAccess;
import com.example.server.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class CurrentUserService {
    private static final String USER_ID = "cnss-user-id";
    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void signIn(HttpSession session, User user) {
        session.setAttribute(USER_ID, user.getId());
    }

    public User requireUser(HttpSession session) {
        Object value = session.getAttribute(USER_ID);
        if (!(value instanceof Long id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in to continue");
        }
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your session is no longer valid"));
    }

    public void requireRole(User user, String... roles) {
        String currentRole = RoleAccess.canonicalRole(user.getRole());
        for (String role : roles) {
            if (role.equals(currentRole)) return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "Your account role (" + user.getRole() + ") cannot perform this action. Allowed roles: " + String.join(", ", roles));
    }

    public void requireBranch(User user, String branch) {
        if (!canAccessBranch(user, branch)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access records for your assigned branch");
        }
    }

    public boolean canAccessBranch(User user, String branch) {
        String role = RoleAccess.canonicalRole(user.getRole());
        return "All branches".equals(user.getBranch())
                || "ORDER_MANAGER".equals(role)
                || "SITE_INSPECTOR".equals(role)
                || "DELIVERY_INSTALLATION_STAFF".equals(role)
                || user.getBranch().equals(branch);
    }
}

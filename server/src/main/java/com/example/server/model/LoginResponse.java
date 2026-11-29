package com.example.server.model;

import com.example.server.config.RoleAccess;

public class LoginResponse {
    private final Long id;
    private final String username;
    private final String displayName;
    private final String role;
    private final String branch;

    public LoginResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.displayName = user.getDisplayName();
        this.role = RoleAccess.canonicalRole(user.getRole());
        this.branch = user.getBranch();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
    public String getBranch() { return branch; }
}

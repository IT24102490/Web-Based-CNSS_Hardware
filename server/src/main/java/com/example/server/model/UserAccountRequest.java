package com.example.server.model;

public class UserAccountRequest {
    private String username;
    private String password;
    private String displayName;
    private String role;
    private String branch;

    public UserAccountRequest() {
    }

    public String getUsername() { 
        return username; 
    }

    public String getPassword() {
         return password; 
        }

    public String getDisplayName() {
         return displayName; 
        }

    public String getRole() {
         return role; 
        }

    public String getBranch() {
         return branch; 
        }

    public void setUsername(String username) {
         this.username = username; 
        }

    public void setPassword(String password) {
         this.password = password; 
        }

    public void setDisplayName(String displayName) { 
        this.displayName = displayName;
       }

    public void setRole(String role) {
         this.role = role;
        }

    public void setBranch(String branch) {
         this.branch = branch; 
        }
}

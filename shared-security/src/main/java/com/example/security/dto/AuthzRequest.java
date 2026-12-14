package com.example.security.dto;

public class AuthzRequest {
    private String username;
    private String permission;

    public AuthzRequest() {} // Default constructor for Jackson

    public AuthzRequest(String username, String permission) {
        this.username = username;
        this.permission = permission;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
}
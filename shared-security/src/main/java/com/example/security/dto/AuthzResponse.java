package com.example.security.dto;

public class AuthzResponse {
    private boolean allowed;

    public AuthzResponse() {} // Default constructor for Jackson

    public AuthzResponse(boolean allowed) {
        this.allowed = allowed;
    }

    public boolean isAllowed() { return allowed; }
    public void setAllowed(boolean allowed) { this.allowed = allowed; }
}
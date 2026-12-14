package com.example.security.evaluator;

import com.example.security.client.AuthzClient;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class CustomPermissionEvaluator implements PermissionEvaluator {

    private final AuthzClient authzClient;

    public CustomPermissionEvaluator(AuthzClient authzClient) {
        this.authzClient = authzClient;
    }

    // This method is triggered by @PreAuthorize("hasPermission('order:create')")
    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        String username = authentication.getName();
        String requiredPermission = permission.toString();

        // Call the AuthZ Service (PDP)
        return authzClient.checkPermission(username, requiredPermission);
    }

    // Required by interface, but we don't need it for this pattern
    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return false;
    }
}
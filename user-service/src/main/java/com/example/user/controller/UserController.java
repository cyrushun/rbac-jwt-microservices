package com.example.user.controller;

import com.example.user.entity.UserProfile;
import com.example.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    //@PreAuthorize("hasAuthority('user:read')")
    @PreAuthorize("hasPermission(null,'user:read')")
    @GetMapping("/{username}/profile")
    public ResponseEntity<UserProfile> getUserProfile(@PathVariable String username) {
        return ResponseEntity.ok(userService.getProfile(username));
    }

    @PreAuthorize("hasPermission(null,'user:read')")
    @GetMapping("/debug-token")
    public Map<String, Object> debugToken() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        return Map.of(
                "username", auth.getName(),
                "authorities", auth.getAuthorities().toString(), // This will show us the parsed permissions!
                "credentials_type", auth.getCredentials().getClass().getSimpleName()
        );
    }
}

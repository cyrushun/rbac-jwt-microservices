package com.example.authz.controller;

import com.example.security.dto.AuthzRequest;
import com.example.security.dto.AuthzResponse;
import com.example.authz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authz")
public class AuthzController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/check")
    public ResponseEntity<AuthzResponse> checkPermission(@RequestBody AuthzRequest request) {
        // 1. Query the live database
        boolean isAllowed = userRepository.hasPermission(request.getUsername(), request.getPermission());

        // 2. Return the decision
        return ResponseEntity.ok(new AuthzResponse(isAllowed));
    }
}
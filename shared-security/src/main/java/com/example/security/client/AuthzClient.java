package com.example.security.client;

import com.example.security.dto.AuthzRequest;
import com.example.security.dto.AuthzResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AuthzClient {

    private final RestClient restClient;

    // Inject the URL from application.yml, default to localhost:8085
    public AuthzClient(@Value("${app.authz.url:http://localhost:8085}") String authzUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(authzUrl)
                .build();
    }

    public boolean checkPermission(String username, String permission) {
        try {
            AuthzResponse response = restClient.post()
                    .uri("/api/authz/check")
                    .body(new AuthzRequest(username, permission))
                    .retrieve()
                    .body(AuthzResponse.class);

            return response != null && response.isAllowed();
        } catch (Exception e) {
            // Fallback: If AuthZ service is down, deny access for safety (Zero Trust)
            System.err.println("AuthZ Service unreachable. Denying access. Error: " + e.getMessage());
            return false;
        }
    }
}
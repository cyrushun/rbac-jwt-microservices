package com.example.authz;

import com.example.security.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Import;

@SpringBootApplication
//@Import(SecurityConfig.class)
@EnableCaching
public class AuthzServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthzServiceApplication.class, args);
    }
}

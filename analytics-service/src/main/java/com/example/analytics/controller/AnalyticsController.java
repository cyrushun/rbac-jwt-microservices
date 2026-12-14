package com.example.analytics.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @PreAuthorize("hasAuthority('report:generate')")
    @GetMapping("/reports")
    public Map<String, String> getReports() {
        return Map.of(
            "report", "Financial Summary Q4 2026",
            "revenue", "$1,234,567"
        );
    }
}

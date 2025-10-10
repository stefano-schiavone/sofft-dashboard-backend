package com.dashboard.SOFFT.Dashboard.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DashboardController {

    @GetMapping("/api/dashboard")
    @PreAuthorize("hasRole('USER')")
    public Map<String, Object> getDashboard() {

        return Map.of(
                "bestSalesman", "John Doe",
                "mostOffers", 120,
                "mostSales", 85,
                "mostRevenue", "$150,000");
    }
}

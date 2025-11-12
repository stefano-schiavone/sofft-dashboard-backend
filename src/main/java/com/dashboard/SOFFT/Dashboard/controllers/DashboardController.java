package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.DashboardData;
<<<<<<< HEAD
import com.dashboard.SOFFT.Dashboard.dto.KPIsDashboardData;
=======
>>>>>>> 09b68bd62839c4a0d209305c2a9e1f5e7f87e2cc
import com.dashboard.SOFFT.Dashboard.services.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // @GetMapping("/dashboard")
    // @PreAuthorize("hasRole('USER')")
    // public Map<String, Object> getDashboard() {

    //     return Map.of(
    //             "bestSalesman", "John Doe",
    //             "mostOffers", 120,
    //             "mostSales", 85,
    //             "mostRevenue", "$150,000");
    // }

    @GetMapping("/dashboard-tv")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<DashboardData> getDashboardTV(){
        return ResponseEntity.ok(dashboardService.getDashboardData());
    }

    @GetMapping("/dashboard-kpis")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<KPIsDashboardData> getKPIs() {
        return ResponseEntity.ok(dashboardService.getKPIsDashboardData());
    }
}

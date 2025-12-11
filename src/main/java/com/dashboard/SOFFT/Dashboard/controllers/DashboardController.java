package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.DashboardData;
import com.dashboard.SOFFT.Dashboard.dto.KPIsDashboardData;
import com.dashboard.SOFFT.Dashboard.services.DashboardService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<KPIsDashboardData> getKPIs(
        @RequestParam(required = false) LocalDateTime startDate,
        @RequestParam(required = false) LocalDateTime endDate,
        @RequestParam(required = false) List<String> salesPersonUuids,
        @RequestParam(required = false) List<String> countryCodes,
        @RequestParam(required = false) List<String> vehicleBrands,
        @RequestParam(required = false) List<String> vehicleTypes,
        @RequestParam(required = false) List<String> incoterms
    ) {
        if (startDate == null) startDate = LocalDateTime.of(1900, 1, 1, 0, 0);
        if (endDate == null) endDate = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        
        String salesPersonUuidsStr = (salesPersonUuids != null && !salesPersonUuids.isEmpty()) 
            ? String.join(",", salesPersonUuids) : null;
        String countryCodesStr = (countryCodes != null && !countryCodes.isEmpty()) 
                ? String.join(",", countryCodes) : null;
        String vehicleBrandsStr = (vehicleBrands != null && !vehicleBrands.isEmpty()) 
                ? String.join(",", vehicleBrands) : null;
        String vehicleTypesStr = (vehicleTypes != null && !vehicleTypes.isEmpty()) 
                ? String.join(",", vehicleTypes) : null;
        String incotermsStr = (incoterms != null && !incoterms.isEmpty()) 
                ? String.join(",", incoterms) : null;

        return ResponseEntity.ok(
            dashboardService.getKPIsDashboardData(
                startDate,
                endDate,
                salesPersonUuidsStr,
                countryCodesStr,
                vehicleBrandsStr,
                vehicleTypesStr,
                incotermsStr
            )
        );
    }
}

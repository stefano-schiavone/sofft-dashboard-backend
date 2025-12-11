package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesOfferService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api") 
@RequiredArgsConstructor
public class SalesOfferController {
    private final ISalesOfferService service;

    @GetMapping("/salesmen/{uuid}/stats")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SalesmanStatsDto> getStats(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getSalesmanStats(uuid));
    }

    @GetMapping("/salesmen/{uuid}/offers-by-month")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getOffersTrend(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getOffersTrend(uuid));
    }

    @GetMapping("/salesmen/offers-by-country")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getSalesOfferPerCompanyByCountry(@RequestParam String countryCode) {
        return ResponseEntity.ok(service.getSalesOffersPerCompanyByCountry(countryCode));
    }

    @GetMapping("/salesmen/offers-per-month-by-country")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<CompanyMonthlyOffers>> getSalesOffersPerMonthByCountry(@RequestParam String countryCode) {
        List<CompanyMonthlyOffers> offers = service.getSalesOffersPerCompanyPerMonth(countryCode);
        return ResponseEntity.ok(offers);
    }

    // Table Data
    @GetMapping("/offers")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<OfferRowDto>> listLatest(
            @RequestParam(defaultValue = "25") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return ResponseEntity.ok(service.listLatest(limit, offset));
    }

    // Main KPI Dashboard
    @GetMapping("/offers/kpis")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OffersKpiDto> getOffersDashboardData() {
        return ResponseEntity.ok(service.getOffersDashboardData());
    }

    // Charts
    @GetMapping("/offers/charts/revenue-by-salesrep")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<SalesRepRevenueDto>> revenueBySalesRepLast30d() {
        return ResponseEntity.ok(service.revenueBySalesRepLast30d());
    }

    @GetMapping("/offers/charts/sent-vs-accepted")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<MonthSentAcceptedDto>> sentVsAcceptedLast6Months() {
        return ResponseEntity.ok(service.sentVsAcceptedLast6Months());
    }

    @GetMapping("/offers/charts/status-breakdown")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getStatusBreakdown() {
        return ResponseEntity.ok(service.getOfferStatusBreakdown());
    }

    @GetMapping("/offers/charts/conversion-funnel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Map<String, Object>>> getConversionFunnel() {
        return ResponseEntity.ok(service.getConversionFunnel());
    }

    @GetMapping("/offers/charts/lead-time")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Map<String, Object>>> getLeadTimeDistribution() {
        return ResponseEntity.ok(service.getLeadTimeDistribution());
    }
}

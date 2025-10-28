package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.dto.SalesmanStatsDto;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesOfferService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/salesmen")
@RequiredArgsConstructor
public class SalesOfferController {
    private final ISalesOfferService service;

    @GetMapping("/{uuid}/stats")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SalesmanStatsDto> getStats(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getSalesmanStats(uuid));
    }

    @GetMapping("/{uuid}/offers-by-month")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getOffersTrend(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getOffersTrend(uuid));
    }

    @GetMapping("/top-country-offers")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> getTopCountryWithMostOffers() {
        String country = service.getTopCountryWithMostOffers();
        return ResponseEntity.ok(country);
    }

    @GetMapping("/offers-by-country")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getSalesOfferPerCompanyByCountry(@RequestParam String countryCode) {
        return ResponseEntity.ok(service.getSalesOffersPerCompanyByCountry(countryCode));
    }

    @GetMapping("/offers-per-month-by-country")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<CompanyMonthlyOffers>> getSalesOffersPerMonthByCountry(@RequestParam String countryCode) {
        List<CompanyMonthlyOffers> offers = service.getSalesOffersPerCompanyPerMonth(countryCode);
        return ResponseEntity.ok(offers);
    }
}

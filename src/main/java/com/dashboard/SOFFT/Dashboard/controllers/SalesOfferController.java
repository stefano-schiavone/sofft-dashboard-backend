package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.dto.SalesmanStatsDto;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesOfferService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/salesmen")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class SalesOfferController {
    private final ISalesOfferService service;

    @GetMapping("/{uuid}/stats")
    public ResponseEntity<SalesmanStatsDto> getStats(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getSalesmanStats(uuid));
    }

    @GetMapping("/{uuid}/offers-by-month")
    public ResponseEntity<List<Object[]>> getOffersTrend(@PathVariable UUID uuid) {
        return ResponseEntity.ok(service.getOffersTrend(uuid));
    }
}

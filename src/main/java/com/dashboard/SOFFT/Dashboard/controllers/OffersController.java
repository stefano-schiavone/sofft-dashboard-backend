package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IOffersService;

// @RestController
// @RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OffersController {

    private final IOffersService service;

    //gets a list of the most recent offers
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<OfferRowDto>> list(
            @RequestParam(defaultValue = "25") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        return ResponseEntity.ok(service.listLatest(limit, offset));
    }
     
    //returns sum kpi metrics 
    @GetMapping("/kpis")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<OffersKpiDto> kpis() {
        return ResponseEntity.ok(service.getKpis());
    }

    //returns total revenue per sales representative
    @GetMapping("/charts/revenue-by-salesrep")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<SalesRepRevenueDto>> revenueBySalesRep() {
        return ResponseEntity.ok(service.revenueBySalesRepLast30d());
    }
 
    //return monthly send vs acccepted offers(6months)
    @GetMapping("/charts/sent-vs-accepted")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<MonthSentAcceptedDto>> sentVsAccepted() {
        return ResponseEntity.ok(service.sentVsAcceptedLast6Months());
    }
}

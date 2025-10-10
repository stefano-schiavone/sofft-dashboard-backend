package com.dashboard.SOFFT.Dashboard.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/sales")
@AllArgsConstructor
public class SalesController {
    private final ISalesService salesService;

    @GetMapping("/top-seller")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<SalesPerson> getTopSeller(){
        SalesPerson returnSeller = salesService.findTopSalesPerson();
        return ResponseEntity.ok(returnSeller);
    }

    @GetMapping("/top-country")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> getTopCountry() {
        String country = salesService.findCountryWithMaxSalesOrders();
        return ResponseEntity.ok(country);
    }

    
}   


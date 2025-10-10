package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.dashboard.SOFFT.Dashboard.dto.SalesmanOption;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesPersonService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/salesmen")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173") 
public class SalesPersonController {

    private final ISalesPersonService service;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<SalesmanOption>> getAllSalesmen() {
        return ResponseEntity.ok(service.getAllSalesmen());
    }
}
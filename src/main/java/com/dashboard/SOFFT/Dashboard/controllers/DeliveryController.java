package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dashboard.SOFFT.Dashboard.services.DeliveryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @GetMapping("/incoterms")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<String>> getIncoterms() {
        return ResponseEntity.ok(deliveryService.getAllIncoterms());
    }
}

package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.OrdersTableDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersStatsDTO;
import com.dashboard.SOFFT.Dashboard.dto.OrdersPageDTO;
import com.dashboard.SOFFT.Dashboard.services.SalesOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/orders") 
@RequiredArgsConstructor
public class SalesOrderController { 

    private final SalesOrderService salesOrderService;

    // This Endpoint is for "Combined API" strategy
    @PreAuthorize("hasRole('USER')") 
    @GetMapping("/page-data")
    public ResponseEntity<OrdersPageDTO> getOrdersPageData() {
        return ResponseEntity.ok(salesOrderService.getOrdersPageData());
    }
    
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/stats")
    public ResponseEntity<OrdersStatsDTO> getStats() {
        return ResponseEntity.ok(salesOrderService.getDashboardStats());
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/table")
    public ResponseEntity<List<OrdersTableDTO>> getTableData() {
        return ResponseEntity.ok(salesOrderService.getOrdersForTable());
    }
}
package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;
<<<<<<< HEAD

=======
>>>>>>> 09b68bd62839c4a0d209305c2a9e1f5e7f87e2cc
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dashboard.SOFFT.Dashboard.model.Product;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IProductService;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/products") 
@AllArgsConstructor

public class ProductController {

    private final IProductService productService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Product>> getProducts(){
        return ResponseEntity.ok(productService.get());
    }

    @GetMapping("/brands")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<String>> getBrands() {
        return ResponseEntity.ok(productService.getDistinctBrands());
    }

    @GetMapping("/brand/{brand}/models")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getModelsByBrand(@PathVariable String brand) {
        return ResponseEntity.ok(productService.getModelCountsByBrand(brand));
    }

    @GetMapping("/topfive-csp-revenue")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getTopFiveProductsRev(){
        return ResponseEntity.ok(productService.getTopCrossSalesProductsByRevenue());
    }

    @GetMapping("/topfive-csp-sales")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getTopFiveProductsSales(){
        return ResponseEntity.ok(productService.getTopCrossSalesProductsByQuantity());
    }

    @GetMapping("/revenue-csp")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getRevenue(){
        return ResponseEntity.ok(productService.getRevenueOverTime());
    }

    @GetMapping("/revenue/{product}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getRevenue(@PathVariable String product) {
        return ResponseEntity.ok(productService.getCrossSellProductData(product));
    }
}

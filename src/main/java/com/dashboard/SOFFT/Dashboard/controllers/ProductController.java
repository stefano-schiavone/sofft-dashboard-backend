package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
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
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Auth in getBrands: " + auth);
        System.out.println("Authorities: " + (auth != null ? auth.getAuthorities() : "null"));
        return ResponseEntity.ok(productService.getDistinctBrands());
    }

    @GetMapping("/brand/{brand}/models")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Object[]>> getModelsByBrand(@PathVariable String brand) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println(auth);
        return ResponseEntity.ok(productService.getModelCountsByBrand(brand));
    }
}

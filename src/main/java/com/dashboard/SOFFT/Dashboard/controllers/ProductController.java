package com.dashboard.SOFFT.Dashboard.controllers;

import java.util.List;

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
@PreAuthorize("hasRole('USER_ROLE')")
public class ProductController {

    private final IProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> getProducts(){
        return ResponseEntity.ok(productService.get());
    }

    @GetMapping("/brands")
    public ResponseEntity<List<String>> getBrands() {
        return ResponseEntity.ok(productService.getDistinctBrands());
    }
    @GetMapping("/brand/{brand}/models")
    public ResponseEntity<List<Object[]>> getModelsByBrand(@PathVariable String brand) {
        return ResponseEntity.ok(productService.getModelCountsByBrand(brand));
    }
}

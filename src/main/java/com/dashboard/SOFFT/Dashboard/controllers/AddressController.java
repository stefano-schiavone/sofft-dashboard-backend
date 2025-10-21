package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IAddressService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/addresses")
@AllArgsConstructor
public class AddressController {

    private final IAddressService addressService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Address>> getAllAddresses() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Auth in getAllAddresses: " + auth);
        System.out.println("Authorities: " + (auth != null ? auth.getAuthorities() : "null"));
        return ResponseEntity.ok(addressService.getAllAddresses());
    }

    @GetMapping("/countries")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<String>> getDistinctCountryCodes() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Auth in getDistinctCountryCodes: " + auth);
        System.out.println("Authorities: " + (auth != null ? auth.getAuthorities() : "null"));
        return ResponseEntity.ok(addressService.getDistinctCountryCodes());
    }

    @GetMapping("/{uuid}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Address> getAddressById(@PathVariable String uuid) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Auth in getAddressById: " + auth);
        Address address = addressService.getAddressById(UUID.fromString(uuid));
        if (address != null) {
            return ResponseEntity.ok(address);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
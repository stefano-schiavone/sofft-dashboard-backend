package com.dashboard.SOFFT.Dashboard.controllers;

import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IVehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {
    private final IVehicleService vehicleService;

    @GetMapping("/types") 
    public ResponseEntity<List<String>> getVehicleTypes()
    {
        return ResponseEntity.ok(vehicleService.getVehicleTypes());
    }

    @GetMapping("/by-type")
    public ResponseEntity<List<VehicleInfo>> getVehiclesByType(@RequestParam(required=false) String type)
    {
        return ResponseEntity.ok(vehicleService.getVehiclesByType(type));
    }
}

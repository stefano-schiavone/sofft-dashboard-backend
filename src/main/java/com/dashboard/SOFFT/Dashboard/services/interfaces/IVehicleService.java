package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;

import java.util.List;

public interface IVehicleService {
    List<String> getVehicleTypes();
    List<VehicleInfo> getVehiclesByType(String type);
    
} 

package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;

import net.datafaker.providers.base.Vehicle;

import java.util.List;

public interface IVehicleService {
    List<String> getVehicleTypes();
    List<VehicleInfo> getVehiclesByType(String type);
    
} 

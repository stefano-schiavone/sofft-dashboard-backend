package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IVehicleService;
import com.dashboard.SOFFT.Dashboard.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService implements IVehicleService{
    private final VehicleRepository vehicleRepository;

    @Override
    public List<String> getVehicleTypes()
    {
        return vehicleRepository.findDistinctProductTypes();
    }

    @Override
    public List<VehicleInfo> getVehiclesByType(String type)
    {
        return vehicleRepository.findVehiclesByType(type);
    }
}

package com.dashboard.SOFFT.Dashboard.dto;

import jakarta.persistence.criteria.CriteriaBuilder.In;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VehicleInfo {
    private String brand;
    private String model;
    private Integer mileage;
    private String productType;
    private String status;
    private String countryCode;
    
}

package com.dashboard.SOFFT.Dashboard.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KPIsDashboardData {
    private String topSalesPerson;
    private String topCountryByOffers;
    private Long offersCreated;
    private Double averageOfferValue;
    private String topVehicleCategoryByValue;
    private List<OffersOverTimeDTO> offersOverTime;
    private List<OffersPerSalesmanDTO> offersPerSalesman;
    private List<OffersPerCountryDTO> offersPerCountry;
    private List<OffersValueOverTimeDTO> offersValueOverTime;
}
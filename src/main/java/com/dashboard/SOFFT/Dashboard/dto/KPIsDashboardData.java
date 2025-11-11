package com.dashboard.SOFFT.Dashboard.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KPIsDashboardData {
    private String topSalesPerson;
    private String topCountryByOffers;
    private String topCountryBySalesOrders;
    private String topCountryByRevenue;
    private List<TopSalesman> topSalesmenByOffers;
    private List<Map<String, Object>> offersPerSalesmanOverTime;
}
package com.dashboard.SOFFT.Dashboard.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OctoberSalesData {

    private BigDecimal totalRevenue;
    private Integer totalOffers;
    private Integer totalOrders;
    private Integer totalLines;

    private String bestSalesman;
    private String topCountryByRevenue;
    private String topCountryByOffers;

    public OctoberSalesData() {}
}

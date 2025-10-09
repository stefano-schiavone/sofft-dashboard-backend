package com.dashboard.SOFFT.Dashboard.dto;


public record SalesmanStatsDto(
    long totalOffers,
    long activeOffers,
    long expiredOffers,
    double averagePrice,
    double totalRevenue
) {}

package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TimelineSummary {
    private long totalOffers;
    private long totalOrders;
    private long totalLines;
    private double totalRevenue;
}

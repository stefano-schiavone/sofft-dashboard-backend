package com.dashboard.SOFFT.Dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimelineSummary {
    private long totalOffers;
    private long totalOrders;
    private long totalLines;
    private double totalRevenue;
    private List<Map<String, Object>> monthlyOffers;
}

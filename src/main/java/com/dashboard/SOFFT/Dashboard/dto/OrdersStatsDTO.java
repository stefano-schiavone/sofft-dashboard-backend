package com.dashboard.SOFFT.Dashboard.dto;

public record OrdersStatsDTO(
    String totalRevenue,
    long pendingOrders,
    long shippedOrders,
    long deliveredOrders30d
) {}
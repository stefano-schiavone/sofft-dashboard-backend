package com.dashboard.SOFFT.Dashboard.dto;

import java.time.LocalDateTime;

public record OrdersTableDTO(
    String uuid,
    String orderId,
    String customerName,
    String salesPersonName,
    String status, // "Pending", "Shipped", etc
    LocalDateTime placedAt,
    double totalValue,
    String currency
) {}
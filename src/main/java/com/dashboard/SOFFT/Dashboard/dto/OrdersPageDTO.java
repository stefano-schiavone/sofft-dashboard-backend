package com.dashboard.SOFFT.Dashboard.dto;

import java.util.List;

public record OrdersPageDTO (
    OrdersStatsDTO stats,
    List<OrdersTableDTO> tableData
) {}

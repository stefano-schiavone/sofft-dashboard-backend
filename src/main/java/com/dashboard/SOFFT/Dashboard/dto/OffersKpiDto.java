package com.dashboard.SOFFT.Dashboard.dto;

public record OffersKpiDto(
        Double totalAcceptedValue,
        Long offersSentLast30d,
        Double conversionRateLast30d,   //0->100
        Integer avgTimeToCloseDays,
        String topSalesRep,
        Double topSalesRepAcceptedValue
) {}

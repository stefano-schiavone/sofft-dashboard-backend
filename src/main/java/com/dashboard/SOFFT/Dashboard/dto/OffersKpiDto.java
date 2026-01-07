package com.dashboard.SOFFT.Dashboard.dto;

public record OffersKpiDto(
        Double totalAcceptedValue,
        Long offersSentLast30d,
        Double conversionRateLast30d,
        Integer avgTimeToCloseDays,
        String topSalesRep,
        Double topSalesRepAcceptedValue,
        
        Long totalOffersCreated,
        Long totalActiveOffers,
        Long totalCompletedOffers,
        Double totalOfferValue,
        
        Long openOffersOlderThan30d
) {}

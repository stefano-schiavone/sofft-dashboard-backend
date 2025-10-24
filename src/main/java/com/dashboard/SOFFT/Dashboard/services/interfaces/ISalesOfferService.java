package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.List;
import java.util.UUID;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.dto.SalesmanStatsDto;

public interface ISalesOfferService {
    SalesmanStatsDto getSalesmanStats(UUID salesmanId);
    List<Object[]> getOffersTrend(UUID salesmanId);
    String getTopCountryWithMostOffers();
    List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode);
    List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode);
} 

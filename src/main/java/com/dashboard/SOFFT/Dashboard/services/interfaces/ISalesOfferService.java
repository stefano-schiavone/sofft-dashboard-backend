package com.dashboard.SOFFT.Dashboard.services.interfaces;

import com.dashboard.SOFFT.Dashboard.dto.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ISalesOfferService {
    // KPI Method
    OffersKpiDto getOffersDashboardData();

    // Table and Charts
    List<OfferRowDto> listLatest(int limit, int offset);
    List<SalesRepRevenueDto> revenueBySalesRepLast30d();
    List<MonthSentAcceptedDto> sentVsAcceptedLast6Months();

    // Salesman Specific
    SalesmanStatsDto getSalesmanStats(UUID salesmanId);
    List<Object[]> getOffersTrend(UUID salesmanId);
    
    // Geo/Company
    List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode);
    List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode);

    List<Object[]> getOfferStatusBreakdown();
    List<Map<String, Object>> getConversionFunnel();
    List<Map<String, Object>> getLeadTimeDistribution();
}

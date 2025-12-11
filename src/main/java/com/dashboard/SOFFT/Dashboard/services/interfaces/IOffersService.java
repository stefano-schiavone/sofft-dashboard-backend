package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.List;
import java.util.UUID; 
import com.dashboard.SOFFT.Dashboard.dto.*;

public interface IOffersService {
    List<OfferRowDto> listLatest(int limit, int offset);
    OffersKpiDto getKpis();
    List<SalesRepRevenueDto> revenueBySalesRepLast30d();
    List<MonthSentAcceptedDto> sentVsAcceptedLast6Months();

    SalesmanStatsDto getSalesmanStats(UUID salesmanId);
    List<Object[]> getOffersTrend(UUID salesmanId);
    List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode);
    List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode);
}

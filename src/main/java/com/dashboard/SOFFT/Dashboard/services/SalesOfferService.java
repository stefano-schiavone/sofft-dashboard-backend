package com.dashboard.SOFFT.Dashboard.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.dto.SalesmanStatsDto;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesOfferService;

@Service
@RequiredArgsConstructor
public class SalesOfferService implements ISalesOfferService {

    private final SalesOfferRepository repo;

    @Override
    public SalesmanStatsDto getSalesmanStats(UUID salesmanId) {
        String id = salesmanId.toString();

        long totalOffers = repo.countBySalesman(id);
        long activeOffers = repo.countActiveBySalesman(id);
        long expiredOffers = repo.countExpiredBySalesman(id);

        Double avgPrice = repo.averageOfferPrice(id);
        Double totalRevenue = repo.totalRevenue(id);

        return new SalesmanStatsDto(
            totalOffers,
            activeOffers,
            expiredOffers,
            avgPrice != null ? avgPrice : 0.0,
            totalRevenue != null ? totalRevenue : 0.0
        );
    }

    @Override
    public List<Object[]> getOffersTrend(UUID salesmanId) {
        String id = salesmanId.toString();
        return repo.offersPerMonth(id);
    }

    @Override
    public String getTopCountryWithMostOffers() {
        List<Object[]> results = repo.countOffersPerCountry();
        if (results.isEmpty()) return null;
        return (String) results.get(0)[0];
    }

    @Override
    public List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode) {
        return repo.countSalesOffersPerCompanyByCountry(countryCode);
    }

    @Override
    public List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode) {
        return repo.countSalesOffersPerCompanyPerMonth(countryCode);
    }
}

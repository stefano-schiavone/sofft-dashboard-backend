package com.dashboard.SOFFT.Dashboard;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.dto.SalesmanStatsDto;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.services.SalesOfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesOfferServiceTest {

    @Mock
    private SalesOfferRepository repo;

    @InjectMocks
    private SalesOfferService salesOfferService;

    @Test
    void testGetSalesmanStats_ReturnsAggregatedData() {
        // Given
        UUID salesmanId = UUID.randomUUID();
        String idString = salesmanId.toString();

        when(repo.countBySalesman(eq(idString))).thenReturn(100L);
        when(repo.countActiveBySalesman(eq(idString))).thenReturn(20L);
        when(repo.countExpiredBySalesman(eq(idString))).thenReturn(5L);
        when(repo.averageOfferPrice(eq(idString))).thenReturn(500.0);
        when(repo.totalRevenue(eq(idString))).thenReturn(50000.0);

        // When
        SalesmanStatsDto stats = salesOfferService.getSalesmanStats(salesmanId);

        // Then
        assertNotNull(stats);
        assertEquals(100L, stats.totalOffers());
        assertEquals(20L, stats.activeOffers());
        assertEquals(5L, stats.expiredOffers());
        
        assertEquals(500.0, stats.averagePrice()); 
        
        assertEquals(50000.0, stats.totalRevenue());
        
        verify(repo).countBySalesman(idString);
        verify(repo).totalRevenue(idString);
    }

    @Test
    void testGetSalesmanStats_HandlesNullValues() {
        UUID salesmanId = UUID.randomUUID();
        String idString = salesmanId.toString();

        lenient().when(repo.countBySalesman(eq(idString))).thenReturn(0L);
        lenient().when(repo.averageOfferPrice(eq(idString))).thenReturn(null); 
        lenient().when(repo.totalRevenue(eq(idString))).thenReturn(null);      

        SalesmanStatsDto stats = salesOfferService.getSalesmanStats(salesmanId);

        assertEquals(0.0, stats.averagePrice());
        assertEquals(0.0, stats.totalRevenue());
    }
    
    @Test
    void testGetOffersTrend() {
        UUID salesmanId = UUID.randomUUID();
        String idString = salesmanId.toString();
        
        List<Object[]> mockTrend = Collections.singletonList(
            new Object[]{1, 10L}
        );
        when(repo.offersPerMonth(eq(idString))).thenReturn(mockTrend);

        List<Object[]> result = salesOfferService.getOffersTrend(salesmanId);
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0)[1]);
    }
    
    @Test
    void testGetSalesOffersPerCompanyByCountry() {
        String country = "NL";

        List<Object[]> mockData = Collections.singletonList(
            new Object[]{"Company A", 5L}
        );
        when(repo.countSalesOffersPerCompanyByCountry(eq(country))).thenReturn(mockData);

        List<Object[]> result = salesOfferService.getSalesOffersPerCompanyByCountry(country);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Company A", result.get(0)[0]);
    }

    @Test
    void testGetSalesOffersPerCompanyPerMonth() {
        String country = "DE";
        CompanyMonthlyOffers mockOffer = new CompanyMonthlyOffers("Comp B", 2025, 10, 50L);
        when(repo.countSalesOffersPerCompanyPerMonth(eq(country))).thenReturn(List.of(mockOffer));

        List<CompanyMonthlyOffers> result = salesOfferService.getSalesOffersPerCompanyPerMonth(country);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Comp B", result.get(0).companyName()); 
    }
}
package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.TimelineSummary;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferLineRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ITimelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TimelineService implements ITimelineService {
    private final SalesOfferRepository offerRepo;
    private final SalesOfferOrderRepository orderRepo;
    private final SalesOfferLineRepository lineRepo;

    @Override
    public TimelineSummary getTimelineSummary(LocalDateTime startDate, LocalDateTime endDate) 
    {
    long totalOffers = offerRepo.countOffersByDateRange(startDate, endDate);
    long totalOrders = orderRepo.countOrdersByDateRange(startDate, endDate);
    long totalLines = lineRepo.countLinesByDateRange(startDate, endDate);
    double totalRevenue = orderRepo.calculateRevenueByDateRange(startDate, endDate);

    List<Object[]> offersOverTime = offerRepo.countOffersGroupedByMonth(startDate, endDate);

    List<Map<String, Object>> monthlyData = offersOverTime.stream()
        .map(row -> Map.of(
            "month", row[0],
            "offers", ((Number) row[1]).longValue()
        ))
        .toList();

    return new TimelineSummary(totalOffers, totalOrders, totalLines, totalRevenue, monthlyData);    
    }
    
}

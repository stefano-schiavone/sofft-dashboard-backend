package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.SalesPersonMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.IsoFields;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private SalesOfferRepository salesOfferRepository;

    @Autowired
    private SalesOfferOrderRepository salesOfferOrderRepository;

    @Autowired
    private SalesPersonRepository salesPersonRepository;

    @Autowired
    private SalesPersonMapper salesPersonMapper;

    private List<WeeklyData> getWeeklyData(LocalDateTime start, LocalDateTime end) {
        List<Object[]> result = salesOfferRepository.getWeeklySummary(start, end);

        Map<Integer, WeeklyData> weeklyMap = new HashMap<>();
        if (result != null) {
            for (Object[] r : result) {
                int weekNum = ((Number) r[0]).intValue();
                long offers = ((Number) r[1]).longValue();
                long value = ((Number) r[2]).longValue();
                weeklyMap.put(weekNum, new WeeklyData("W-" + weekNum, offers, value));
            }
        }

        List<WeeklyData> weeklyList = new ArrayList<>();
        LocalDate current = start.toLocalDate();
        LocalDate endDate = end.toLocalDate();
        while (!current.isAfter(endDate)) {
            int weekNum = current.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
            WeeklyData wd = weeklyMap.getOrDefault(weekNum, new WeeklyData("W-" + weekNum, 0L, 0L));
            if (weeklyList.stream().noneMatch(w -> w.getWeek().equals(wd.getWeek()))) {
                weeklyList.add(wd);
            }
            current = current.plusWeeks(1);
        }

        return weeklyList;
    }

    public List<TopSalesman> getTopSalesmen() {
        List<Object[]> result = salesOfferRepository.getTopSalesmen();
        if (result == null || result.isEmpty()) return Collections.emptyList();

        return result.stream()
                .map(r -> new TopSalesman(
                        (String) r[0],              // sales name
                        ((Number) r[1]).longValue(), // offers count
                        ((Number) r[2]).longValue()  // total value
                ))
                .collect(Collectors.toList());
    }

    public List<TopCountry> getTopCountries() {
        List<Object[]> result = salesOfferRepository.getTopCountries();
        if (result == null || result.isEmpty()) return Collections.emptyList();

        return result.stream()
                .map(r -> new TopCountry(
                        (String) r[0],              // country name
                        ((Number) r[1]).longValue(), // offers count
                        ((Number) r[2]).longValue()  // total value
                ))
                .collect(Collectors.toList());
    }

    public List<OffersPerVehicle> getOffersPerVehicle30Days() {
        LocalDateTime startDate = LocalDateTime.now().minusDays(29);
        List<Object[]> result = salesOfferRepository.getOffersPerVehicleLast30Days(startDate);

        Map<String, Map<String, Integer>> mapByDate = new LinkedHashMap<>();

        for (Object[] row : result) {
            String date = row[0].toString();
            String vehicleType = (String) row[1];
            int offers = ((Number) row[2]).intValue();

            mapByDate.computeIfAbsent(date, k -> new HashMap<>())
                    .merge(vehicleType, offers, Integer::sum);
        }

        List<OffersPerVehicle> offersPerVehicle30 = new ArrayList<>();
        mapByDate.forEach((date, vehicleMap) -> {
            offersPerVehicle30.add(new OffersPerVehicle(date, vehicleMap));
        });

        return offersPerVehicle30;
    }

    public DashboardData getDashboardData() {
        LocalDateTime start = LocalDateTime.now().minusWeeks(14); 
        LocalDateTime end = LocalDateTime.now();

        List<WeeklyData> weekly = getWeeklyData(start, end);
        List<TopSalesman> topSalesmen = getTopSalesmen();
        List<TopCountry> topCountries = getTopCountries();
        List<OffersPerVehicle> offersPerVehicle30 = getOffersPerVehicle30Days();

        List<Object[]> resultList = salesOfferRepository.getTotalOffersAndValue();

        long totalOffers = 0L;
        long totalValue = 0L;

        if (resultList != null && !resultList.isEmpty()) {
            Object[] row = resultList.get(0);
            totalOffers = ((Number) row[0]).longValue();
            totalValue = ((Number) row[1]).longValue();
        }


        Double leadTime = salesOfferRepository.getAverageLeadTime();
        if (leadTime == null) leadTime = 0.0;

        Summary summary = new Summary(totalOffers, totalValue, leadTime);

        return new DashboardData(weekly, summary, topSalesmen, topCountries, offersPerVehicle30);
    }

    public KPIsDashboardData getKPIsDashboardData() {
        String topSalesPerson = salesPersonRepository.findTopSalesPersonName();

        String topCountryOffersCode = salesOfferRepository.findTopCountryWithMostOffers();
        String topCountryByOffers = convertCountryCode(topCountryOffersCode);

        String topCountrySalesCode = salesOfferOrderRepository.findTopCountryWithMostSalesOrders();
        String topCountryBySalesOrders = convertCountryCode(topCountrySalesCode);

        String topCountryRevenueCode = salesOfferOrderRepository.findTopCountryWithHighestRevenue();
        String topCountryByRevenue = convertCountryCode(topCountryRevenueCode);

        List<TopSalesman> topSalesmenByOffers = salesOfferRepository.getTopSalesmen()
            .stream()
            .map(obj -> new TopSalesman(
                    (String) obj[0],                // name
                    ((Number) obj[1]).longValue(),  // offers
                    0L                           
            ))
            .collect(Collectors.toList());

        List<OffersPerSalesmanOverTime> rawOffers = salesOfferRepository.getOffersPerSalesmanOverTimeThisYear()
            .stream()
            .map(obj -> new OffersPerSalesmanOverTime(
                (String) obj[0],                // salesman name
                (String) obj[1],                // month name 
                ((Number) obj[2]).longValue()   // offers
            ))
            .collect(Collectors.toList());
    
        Set<String> salesmen = rawOffers.stream()
                .map(OffersPerSalesmanOverTime::getSalesmanName)
                .collect(Collectors.toSet());
        
        String[] monthNames = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        
        List<Map<String, Object>> pivotedOffers = new ArrayList<>();
        
        for (String month : monthNames) {
            Map<String, Object> monthData = new LinkedHashMap<>();
            monthData.put("month", month);
        
            for (String salesman : salesmen) {
                Optional<OffersPerSalesmanOverTime> match = rawOffers.stream()
                        .filter(o -> o.getMonth().equals(month) && o.getSalesmanName().equals(salesman))
                        .findFirst();
        
                monthData.put(salesman, match.map(OffersPerSalesmanOverTime::getOffers).orElse(0L));
            }
        
            pivotedOffers.add(monthData);
        }

        return new KPIsDashboardData(
            topSalesPerson,
            topCountryByOffers,
            topCountryBySalesOrders,
            topCountryByRevenue,
            topSalesmenByOffers,
            pivotedOffers
        );
    }

    // Helper to convert country code into country
    private String convertCountryCode(String code) {
        if (code == null) return "Unknown";
        try {
            Locale locale = new Locale("", code);
            String countryName = locale.getDisplayCountry(Locale.ENGLISH);
            return (countryName == null || countryName.isBlank()) ? "Unknown" : countryName;
        } catch (Exception e) {
            return "Unknown";
        }
    }
}

package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferOrderRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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

    public KPIsDashboardData getKPIsDashboardData(
        LocalDateTime startDate,
        LocalDateTime endDate,
        String salesPersonUuids, 
        String countryCodes,
        String vehicleBrands,
        String vehicleTypes,
        String incoterms
    ) {
        // Top sales person
        String topSalesPerson = salesPersonRepository.findTopSalesPersonNameByOfferCount(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
        if (topSalesPerson == null) topSalesPerson = "No data yet";

        // Top country by offers
        String topCountryOffersCode = salesOfferRepository.findTopCountryWithMostOffers(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
        String topCountryByOffers = (topCountryOffersCode == null) 
            ? "No data yet" 
            : convertCountryCode(topCountryOffersCode);

        // Offers created
        Long offersCreated = salesOfferRepository.offersCreated(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
        if (offersCreated == null) offersCreated = 0L;

        // Average offer value
        Double averageOfferValue = salesOfferRepository.averageOfferValue(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
        if (averageOfferValue == null) averageOfferValue = 0.0;

        // Top vehicle category by value
        String topVehicleCategoryByValue = salesOfferRepository.topVehicleCategoryByValue(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
        if (topVehicleCategoryByValue == null) topVehicleCategoryByValue = "No data yet";

        // Offers Over Time (line chart)
        List<OffersOverTimeDTO> offersOverTime = getOffersOverTime(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );

        // Offers Per Salesman (bar chart)
        List<OffersPerSalesmanDTO> offersPerSalesman = getOffersPerSalesman(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );

        // Offers Per Country (bar chart)
        List<OffersPerCountryDTO> offersPerCountry = getOffersPerCountry(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );

        // Offers Value Over Time (line chart)
        List<OffersValueOverTimeDTO> offersValueOverTime = getOffersValueOverTime(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );

        return new KPIsDashboardData(
            topSalesPerson,
            topCountryByOffers,
            offersCreated,
            averageOfferValue,
            topVehicleCategoryByValue,
            offersOverTime,
            offersPerSalesman,
            offersPerCountry,
            offersValueOverTime
        );
    }

    // Helper to convert country code into country
    private String convertCountryCode(String code) {
        if (code == null) return "Unknown";
    
        try {
            for (String iso2 : Locale.getISOCountries()) {
                Locale locale = new Locale("", iso2);
                if (locale.getISO3Country().equalsIgnoreCase(code)) {
                    String countryName = locale.getDisplayCountry(Locale.ENGLISH);
                    return (countryName == null || countryName.isBlank()) ? "Unknown" : countryName;
                }
            }
            return "Unknown";
        } catch (Exception e) {
            return "Unknown";
        }
    }    

    public List<OffersOverTimeDTO> getOffersOverTime(
        LocalDateTime startDate,
        LocalDateTime endDate,
        String salesPersonUuids, 
        String countryCodes,
        String vehicleBrands,
        String vehicleTypes,
        String incoterms
    ) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);

        List<Object[]> raw;
        if (days <= 30) { 
            raw = salesOfferRepository.getOffersOverTimeByDay(
                startDate, endDate, salesPersonUuids, countryCodes,
                vehicleBrands, vehicleTypes, incoterms
            );
        } 
        else if (days <= 365) { 
            raw = salesOfferRepository.getOffersOverTimeByMonth(
                startDate, endDate, salesPersonUuids, countryCodes,
                vehicleBrands, vehicleTypes, incoterms
            );
        } 
        else { 
            raw = salesOfferRepository.getOffersOverTimeByYear(
                startDate, endDate, salesPersonUuids, countryCodes,
                vehicleBrands, vehicleTypes, incoterms
            );
        }

        return raw.stream()
            .map(r -> new OffersOverTimeDTO(
                formatPeriod(r[0].toString()),
                ((Number) r[1]).longValue()
            ))    
            .collect(Collectors.toList());
    }

    public List<OffersPerSalesmanDTO> getOffersPerSalesman(
        LocalDateTime startDate,
        LocalDateTime endDate,
        String salesPersonUuids, 
        String countryCodes,
        String vehicleBrands,
        String vehicleTypes,
        String incoterms
    ) {
        List<Object[]> raw = salesOfferRepository.getOffersPerSalesman(
            startDate, endDate, salesPersonUuids, countryCodes,
            vehicleBrands, vehicleTypes, incoterms
        );

        return raw.stream()
            .map(r -> new OffersPerSalesmanDTO(
                    r[0].toString(),
                    ((Number) r[1]).longValue()
            ))
            .collect(Collectors.toList());
    }

    public List<OffersPerCountryDTO> getOffersPerCountry(
        LocalDateTime startDate,
        LocalDateTime endDate,
        String salesPersonUuids, 
        String countryCodes,
        String vehicleBrands,
        String vehicleTypes,
        String incoterms
    ) {
        List<Object[]> raw = salesOfferRepository.getOffersPerCountry(
            startDate, endDate, salesPersonUuids, countryCodes, vehicleBrands, vehicleTypes, incoterms
        );
    
        return raw.stream()
            .map(r -> new OffersPerCountryDTO( r[0] != null ? r[0].toString() : "Unknown", ((Number) r[1]).longValue()))
            .collect(Collectors.toList());
    }    

    public List<OffersValueOverTimeDTO> getOffersValueOverTime(
        LocalDateTime startDate,
        LocalDateTime endDate,
        String salesPersonUuids, 
        String countryCodes,
        String vehicleBrands,
        String vehicleTypes,
        String incoterms
    ) {

        long days = ChronoUnit.DAYS.between(startDate, endDate);

        List<Object[]> raw;

        if (days <= 30) { 
            raw = salesOfferRepository.getOffersValueOverTimeByDay(
                    startDate, endDate, salesPersonUuids, countryCodes,
                    vehicleBrands, vehicleTypes, incoterms
            );
        } else if (days <= 365) {
            raw = salesOfferRepository.getOffersValueOverTimeByMonth(
                    startDate, endDate, salesPersonUuids, countryCodes,
                    vehicleBrands, vehicleTypes, incoterms
            );
        } else {
            raw = salesOfferRepository.getOffersValueOverTimeByYear(
                    startDate, endDate, salesPersonUuids, countryCodes,
                    vehicleBrands, vehicleTypes, incoterms
            );
        }

        return raw.stream()
            .map(r -> new OffersValueOverTimeDTO(
                formatPeriod(r[0].toString()),
                r[1] != null ? ((Number) r[1]).doubleValue() : 0.0
            ))
            .collect(Collectors.toList());
    }

    private String formatPeriod(String periodStr) {
        try {
            if (periodStr.length() == 10) { 
                // yyyy-MM-dd → 01 Jan 2025
                LocalDate date = LocalDate.parse(periodStr);
                return date.getDayOfMonth() + " " +
                       date.getMonth().toString().substring(0, 3).toLowerCase().substring(0,1).toUpperCase()
                       + date.getMonth().toString().substring(1,3).toLowerCase() +
                       " " + date.getYear();
            } 
            else if (periodStr.length() == 7) { 
                // yyyy-MM → Jan 2025
                YearMonth ym = YearMonth.parse(periodStr);
                String month = ym.getMonth().toString();
                String formattedMonth = month.substring(0,1).toUpperCase() + month.substring(1,3).toLowerCase();
                return formattedMonth + " " + ym.getYear();
            }
            else {  
                // yyyy → 2025
                return periodStr;
            }
    
        } catch (Exception e) {
            return periodStr; // fallback
        }
    }    
}

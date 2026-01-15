package com.dashboard.SOFFT.Dashboard.services;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesOfferService;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;

@Service
@RequiredArgsConstructor
public class SalesOfferService implements ISalesOfferService {

   private final SalesOfferRepository repo;

   @Override
   public List<Object[]> getOfferStatusBreakdown() {
      return repo.getOfferStatusCounts();
   }

   @Override
   public List<Map<String, Object>> getConversionFunnel() {
      long total = repo.countTotalOffers();
      List<Object[]> statusCounts = repo.getOfferStatusCounts();
      long sentCount = 0;
      long acceptedCount = 0;
      for (Object[] row : statusCounts) {
         int status = ((Number) row[0]).intValue();
         long count = ((Number) row[1]).longValue();
         if (status >= 2)
            sentCount += count;
         if (status == 3)
            acceptedCount += count;
      }
      long orderedCount = repo.countOffersWithOrders();
      List<Map<String, Object>> funnel = new ArrayList<>();
      funnel.add(createFunnelStage("Created", total, "#8884d8"));
      funnel.add(createFunnelStage("Sent", sentCount, "#82ca9d"));
      funnel.add(createFunnelStage("Accepted", acceptedCount, "#ffc658"));
      funnel.add(createFunnelStage("Ordered", orderedCount, "#ff7300"));
      return funnel;
   }

   private Map<String, Object> createFunnelStage(String stage, long count, String fill) {
      Map<String, Object> map = new HashMap<>();
      map.put("stage", stage);
      map.put("count", count);
      map.put("fill", fill);
      return map;
   }

   @Override
   public List<Map<String, Object>> getLeadTimeDistribution() {
      List<Integer> daysList = repo.getAcceptedOfferLeadTimes();
      int d0_7 = 0, d8_14 = 0, d15_30 = 0, d30plus = 0;
      for (Integer days : daysList) {
         if (days == null)
            continue;
         if (days <= 7)
            d0_7++;
         else if (days <= 14)
            d8_14++;
         else if (days <= 30)
            d15_30++;
         else
            d30plus++;
      }
      List<Map<String, Object>> histogram = new ArrayList<>();
      histogram.add(createHistogramBin("0-7 Days", d0_7));
      histogram.add(createHistogramBin("8-14 Days", d8_14));
      histogram.add(createHistogramBin("15-30 Days", d15_30));
      histogram.add(createHistogramBin("30+ Days", d30plus));
      return histogram;
   }

   private Map<String, Object> createHistogramBin(String range, int count) {
      Map<String, Object> map = new HashMap<>();
      map.put("range", range);
      map.put("count", count);
      return map;
   }

   @Override
   public OffersKpiDto getOffersDashboardData() {
      Double totalAccepted = repo.sumAcceptedLast30Days();
      Long sent30d = repo.countSentLast30Days();
      Long accepted30d = repo.countAcceptedLast30Days();

      Double conversionRate = 0.0;
      if (sent30d != null && sent30d > 0 && accepted30d != null) {
         conversionRate = (double) accepted30d / sent30d * 100;
      }
      Double avgClose = repo.avgDaysToCloseAccepted();
      Integer avgCloseInt = avgClose != null ? (int) Math.round(avgClose) : 0;
      String topRepName = "N/A";
      Double topRepValue = 0.0;
      List<Object[]> topRep = repo.topSalesRepAcceptedLast30d();
      if (!topRep.isEmpty()) {
         topRepName = safeCast(topRep.get(0)[0], String.class);
         topRepValue = safeCastNumber(topRep.get(0)[1]).doubleValue();
      }
      Long totalCreated = repo.countTotalOffers();
      Long totalActive = repo.countActiveOffers();
      Long totalCompleted = repo.countCompletedOffers();
      Double totalValue = repo.sumTotalOfferValue();
      LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
      Long staleOffers = repo.countOpenOffersOlderThan(thirtyDaysAgo);

      return new OffersKpiDto(
            totalAccepted != null ? totalAccepted : 0.0,
            sent30d != null ? sent30d : 0L,
            conversionRate,
            avgCloseInt,
            topRepName,
            topRepValue != null ? topRepValue : 0.0,
            totalCreated != null ? totalCreated : 0L,
            totalActive != null ? totalActive : 0L,
            totalCompleted != null ? totalCompleted : 0L,
            totalValue != null ? totalValue : 0.0,
            staleOffers != null ? staleOffers : 0L);
   }

   @Override
   public List<OfferRowDto> listLatest(int limit, int offset) {
      List<Object[]> raw = repo.findLatestOffers(limit);
      List<OfferRowDto> out = new ArrayList<>();
      int to = Math.min(raw.size(), offset + limit);
      for (int i = offset; i < to; i++) {
         Object[] r = raw.get(i);
         String uuid = safeCast(r[0], String.class);
         String referenceId = safeCast(r[1], String.class);
         String customerName = safeCast(r[2], String.class);
         String salesPersonName = safeCast(r[3], String.class);
         Integer status = safeCastNumber(r[4]) != null ? safeCastNumber(r[4]).intValue() : null;
         LocalDateTime expiresAt = null;
         if (r[5] instanceof Timestamp ts)
            expiresAt = ts.toLocalDateTime();
         BigDecimal totalValue = toBigDecimal(r[6]);
         String currency = safeCast(r[7], String.class);
         out.add(new OfferRowDto(uuid, referenceId, customerName, salesPersonName, status, expiresAt,
               totalValue.doubleValue(), currency));
      }
      return out;
   }

   @Override
   public List<SalesRepRevenueDto> revenueBySalesRepLast30d() {
      List<Object[]> rows = repo.revenueBySalesRepLast30d();
      List<SalesRepRevenueDto> out = new ArrayList<>();
      for (Object[] r : rows) {
         String name = safeCast(r[0], String.class);
         BigDecimal total = toBigDecimal(r[1]);
         out.add(new SalesRepRevenueDto(name, total.doubleValue()));
      }
      return out;
   }

   @Override
   public List<MonthSentAcceptedDto> sentVsAcceptedLast6Months() {
      List<Object[]> rows = repo.sentVsAcceptedLast6Months();
      List<MonthSentAcceptedDto> out = new ArrayList<>();
      for (Object[] r : rows) {
         String month = safeCast(r[0], String.class);
         Long sent = safeCastNumber(r[1]) != null ? safeCastNumber(r[1]).longValue() : 0L;
         Long accepted = safeCastNumber(r[2]) != null ? safeCastNumber(r[2]).longValue() : 0L;
         out.add(new MonthSentAcceptedDto(month, sent, accepted));
      }
      return out;
   }

   @Override
   public SalesmanStatsDto getSalesmanStats(UUID salesmanId) {
      String id = salesmanId.toString();
      long totalOffers = repo.countBySalesman(id);
      long activeOffers = repo.countActiveBySalesman(id);
      long expiredOffers = repo.countExpiredBySalesman(id);
      Double avgPrice = repo.averageOfferPrice(id);
      Double totalRevenue = repo.totalRevenue(id);
      return new SalesmanStatsDto(totalOffers, activeOffers, expiredOffers, avgPrice != null ? avgPrice : 0.0,
            totalRevenue != null ? totalRevenue : 0.0);
   }

   @Override
   public List<Object[]> getOffersTrend(UUID salesmanId) {
      return repo.offersPerMonth(salesmanId.toString());
   }

   @Override
   public List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode) {
      return repo.countSalesOffersPerCompanyByCountry(countryCode);
   }

   @Override
   public List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode) {
      List<Object[]> rows = repo.countSalesOffersPerCompanyPerMonth(countryCode);
      List<CompanyMonthlyOffers> out = new ArrayList<>();
      for (Object[] r : rows) {
         // columns: c.name, year, month, offers
         String name = safeCast(r[0], String.class);
         int year = safeCastNumber(r[1]) != null ? safeCastNumber(r[1]).intValue() : 0;
         int month = safeCastNumber(r[2]) != null ? safeCastNumber(r[2]).intValue() : 0;
         long offers = safeCastNumber(r[3]) != null ? safeCastNumber(r[3]).longValue() : 0L;
         out.add(new CompanyMonthlyOffers(name, year, month, offers));
      }
      return out;
   }

   // Helpers
   private static <T> T coalesce(T value, T defaultValue) {
      return value == null ? defaultValue : value;
   }

   @SuppressWarnings("unchecked")
   private static <T> T safeCast(Object value, Class<T> type) {
      if (type.isInstance(value))
         return (T) value;
      return null;
   }

   private static Number safeCastNumber(Object value) {
      if (value == null)
         return null;
      if (value instanceof Number)
         return (Number) value;
      try {
         return Double.parseDouble(value.toString());
      } catch (Exception e) {
         return null;
      }
   }

   private static BigDecimal toBigDecimal(Object value) {
      if (value == null)
         return BigDecimal.ZERO;
      if (value instanceof BigDecimal bd)
         return bd;
      if (value instanceof Number num)
         return BigDecimal.valueOf(num.doubleValue());
      try {
         return new BigDecimal(value.toString());
      } catch (Exception e) {
         return BigDecimal.ZERO;
      }
   }
}

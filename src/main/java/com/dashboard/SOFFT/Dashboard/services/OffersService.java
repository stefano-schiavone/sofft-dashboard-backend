package com.dashboard.SOFFT.Dashboard.services;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.dashboard.SOFFT.Dashboard.dto.*;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IOffersService;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;

@Service
@RequiredArgsConstructor
public class OffersService implements IOffersService {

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
            totalRevenue != null ? totalRevenue : 0.0);
   }

   @Override
   public OffersKpiDto getKpis() {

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
         topRepName = (String) topRep.get(0)[0];
         topRepValue = (Double) topRep.get(0)[1];
      }

      // all time KPIs
      Long totalCreated = repo.countTotalOffers();
      Long totalActive = repo.countActiveOffers();
      Long totalCompleted = repo.countCompletedOffers();
      Double totalValue = repo.sumTotalOfferValue();

      // stale offers (>30d)
      LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
      Long staleOffers = repo.countOpenOffersOlderThan(thirtyDaysAgo);

      return new OffersKpiDto(
            totalAccepted != null ? totalAccepted : 0.0,
            sent30d != null ? sent30d : 0L,
            conversionRate,
            avgCloseInt,
            topRepName,
            topRepValue != null ? topRepValue : 0.0,

            totalCreated,
            totalActive,
            totalCompleted,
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

         out.add(new OfferRowDto(uuid, referenceId, customerName, salesPersonName,
               status, expiresAt, totalValue.doubleValue(), currency));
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
   public List<Object[]> getOffersTrend(UUID salesmanId) {
      String id = salesmanId.toString();
      return repo.offersPerMonth(id);
   }

   @Override
   public List<Object[]> getSalesOffersPerCompanyByCountry(String countryCode) {
      return repo.countSalesOffersPerCompanyByCountry(countryCode);
   }

   @Override
   public List<CompanyMonthlyOffers> getSalesOffersPerCompanyPerMonth(String countryCode) {
      List<Object[]> raw = repo.countSalesOffersPerCompanyPerMonth(countryCode);
      List<CompanyMonthlyOffers> result = new ArrayList<>();
      for (Object[] row : raw) {
         String name = (String) row[0];
         int year = ((Number) row[1]).intValue();
         int month = ((Number) row[2]).intValue();
         long offers = ((Number) row[3]).longValue();
         result.add(new CompanyMonthlyOffers(name, year, month, offers));
      }
      return result;
   }

   // helper methods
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

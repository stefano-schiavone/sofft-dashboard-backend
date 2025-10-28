package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface SalesOfferRepository extends JpaRepository<SalesOfferEntity, UUID> {

  // total offers for each salesman
  @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId")
  long countBySalesman(String salesmanId);

  // active offers (status = 1)
  @Query(
      "SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.status"
          + " = 1")
  long countActiveBySalesman(String salesmanId);

  // expired offers
  @Query(
      "SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND"
          + " o.expiresAt < CURRENT_TIMESTAMP")
  long countExpiredBySalesman(String salesmanId);

  // average price
  @Query(
      """
      SELECT AVG(p.amount)
      FROM SalesOfferEntity o
      JOIN o.totalPriceExcludingVat p
      WHERE o.salesPerson.uuid = :salesmanId
      """)
  Double averageOfferPrice(String salesmanId);

  // total revenue
  @Query(
      """
      SELECT SUM(p.amount)
      FROM SalesOfferEntity o
      JOIN o.totalPriceExcludingVat p
      WHERE o.salesPerson.uuid = :salesmanId
      """)
  Double totalRevenue(String salesmanId);

  // offers per month
  @Query(
      """
      SELECT MONTH(o.createdAt), COUNT(o)
      FROM SalesOfferEntity o
      WHERE o.salesPerson.uuid = :salesmanId
      GROUP BY MONTH(o.createdAt)
      ORDER BY MONTH(o.createdAt)
      """)
  List<Object[]> offersPerMonth(String salesmanId);


  // 🔹 offers per country
  @Query(
      """
      SELECT a.countryCode, COUNT(o)
      FROM SalesOfferEntity o
      JOIN o.customerCompany.addresses a
      GROUP BY a.countryCode
      ORDER BY COUNT(o) DESC
      """)
  List<Object[]> countOffersPerCountry();

  // 🔹 offers per company per month (mapped to DTO)
  @Query(
"""
    SELECT new com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers(
        o.customerCompany.name,
        YEAR(o.createdAt),
        MONTH(o.createdAt),
        COUNT(o)
    )
    FROM SalesOfferEntity o
    JOIN o.customerCompany.addresses a
    WHERE a.countryCode = :countryCode
    GROUP BY o.customerCompany.name, YEAR(o.createdAt), MONTH(o.createdAt)
    ORDER BY o.customerCompany.name, YEAR(o.createdAt), MONTH(o.createdAt)
""")
  List<CompanyMonthlyOffers> countSalesOffersPerCompanyPerMonth(String countryCode);

  @Query(value = """
         SELECT DATEPART(WEEK, s.created_at) AS week,
                COUNT(*) AS offers,
                SUM(p.amount) AS value
         FROM sales_offer s
         JOIN price p ON s.total_price_excluding_vat_uuid = p.uuid
         WHERE s.created_at >= ? AND s.created_at <= ?
         GROUP BY DATEPART(WEEK, s.created_at)
         ORDER BY week
          """, nativeQuery = true)
  List<Object[]> getWeeklySummary(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  @Query(value = """
        SELECT TOP 5
               sp.name AS sales_name,
               COUNT(so.uuid) AS offers,
               SUM(p.amount) AS value
        FROM sales_offer so
        JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
        JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
        GROUP BY sp.name
        ORDER BY value DESC
        """, nativeQuery = true)
  List<Object[]> getTopSalesmen();

  @Query(value = """
          SELECT TOP 5
                 a.country_code AS country,
                 COUNT(so.uuid) AS offers,
                 SUM(p.amount) AS value
          FROM sales_offer so
          JOIN sales_offer_line sol ON sol.uuid = so.sales_offer_lines_uuid
          JOIN product pr ON pr.uuid = sol.product_uuid
          JOIN location l ON l.uuid = pr.location_uuid
          JOIN address a ON a.uuid = l.address_uuid
          JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
          GROUP BY a.country_code
          ORDER BY value DESC
          """, nativeQuery = true)
  List<Object[]> getTopCountries();

  @Query(value = """
        SELECT CAST(s.created_at AS DATE) AS day,
               p.brand AS vehicle_type,
               COUNT(sol.uuid) AS offers
        FROM sales_offer_line sol
        JOIN product p ON sol.product_uuid = p.uuid
        JOIN sales_offer s ON sol.uuid = s.sales_offer_lines_uuid
        WHERE s.created_at >= :startDate
        GROUP BY CAST(s.created_at AS DATE), p.brand
        ORDER BY day
        """, nativeQuery = true)
  List<Object[]> getOffersPerVehicleLast30Days(@Param("startDate") LocalDateTime startDate);

  @Query(value = """
        SELECT COUNT(*) AS total_offers,
               SUM(p.amount) AS total_value
        FROM sales_offer so
        JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
        """, nativeQuery = true)
  List<Object[]> getTotalOffersAndValue();

  @Query(value = """
          SELECT AVG(d.transport_days) AS avg_lead_time
          FROM sales_offer_line sol
          JOIN sales_offer so ON sol.uuid = so.sales_offer_lines_uuid
          JOIN delivery d ON sol.delivery_uuid = d.uuid
          WHERE d.transport_days IS NOT NULL
          """, nativeQuery = true)
  Double getAverageLeadTime();


  //Offers per company by country
   @Query("""
         SELECT c.name AS companyName, COUNT(o) AS offerCount
         FROM SalesOfferEntity o
         JOIN o.customerCompany c
         JOIN c.addresses a
         WHERE (:countryCode IS NULL OR a.countryCode = :countryCode)
         GROUP BY c.name
         ORDER BY offerCount DESC
         """)
  List<Object[]> countSalesOffersPerCompanyByCountry(@Param("countryCode") String countryCode);

       //needed for time filter
       @Query(
              value = """
              SELECT COUNT(*) 
              FROM sales_offer 
              WHERE (:startDate IS NULL OR created_at >= :startDate)
              AND (:endDate IS NULL OR created_at <= :endDate)
              """,
              nativeQuery = true
              )
       long countOffersByDateRange(@Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate);
 
       //needed for time filter 
       @Query(
              value = """
              SELECT 
                     FORMAT(created_at, 'yyyy-MM') AS month,
                     COUNT(*) AS totalOffers
              FROM sales_offer
              WHERE (:startDate IS NULL OR created_at >= :startDate)
              AND (:endDate IS NULL OR created_at <= :endDate)
              GROUP BY FORMAT(created_at, 'yyyy-MM')
              ORDER BY month
              """,
              nativeQuery = true
              )
              List<Object[]> countOffersGroupedByMonth(
                     @Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate
              );
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import com.dashboard.SOFFT.Dashboard.repository.projection.SalesOfferMapLocationProjection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOfferRepository extends JpaRepository<SalesOfferEntity, UUID> {
   // Average Offer Value (C)
   @Query(value = """
          SELECT AVG(p.amount) AS average_offer_value_c
          FROM sales_offer so
          JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (
                  SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (
                  SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
               )
            ))
            AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (
                  SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
               )
            ))
         """, nativeQuery = true)
   Double averageOfferValue(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offers Created
   @Query(value = """
          SELECT COUNT(DISTINCT so.uuid)
          FROM sales_offer so
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (
                  SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (
                  SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
               )
            ))
            AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (
                  SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
               )
            ))
         """, nativeQuery = true)
   Long offersCreated(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Top Vehicle Category (by value)
   @Query(value = """
          SELECT p.type
          FROM sales_offer so
          JOIN sales_offer_line sol ON sol.sales_offer_uuid = so.uuid
          JOIN product p ON p.uuid = sol.product_uuid
          JOIN price pr ON pr.uuid = sol.product_price_uuid
          JOIN delivery d ON d.uuid = sol.delivery_uuid
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR p.product_type IN (
               SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
            ))
            AND (:incotermsStr IS NULL OR d.incoterm IN (
               SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
            ))
          ORDER BY pr.amount DESC
          LIMIT 1
         """, nativeQuery = true)
   String topVehicleCategoryByValue(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offers over time - Group by Day (<= 30 days)
   @Query(value = """
          SELECT CAST(so.created_at AS DATE) AS period,
                 COUNT(DISTINCT so.uuid) AS offers_count
          FROM sales_offer so
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (
                  SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (
                  SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
               )
            ))
            AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (
                  SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
               )
            ))
          GROUP BY CAST(so.created_at AS DATE)
          ORDER BY period ASC
         """, nativeQuery = true)
   List<Object[]> getOffersOverTimeByDay(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Group by Month (>31 days & <= 365 days)
   @Query(value = """
          SELECT to_char(so.created_at, 'YYYY-MM') AS period,
                 COUNT(DISTINCT so.uuid) AS offers_count
          FROM sales_offer so
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (
                  SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (
                  SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
               )
            ))
            AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (
                  SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
               )
            ))
          GROUP BY to_char(so.created_at, 'YYYY-MM')
          ORDER BY period
         """, nativeQuery = true)
   List<Object[]> getOffersOverTimeByMonth(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   @Query(value = """
         SELECT AVG(d.transport_days) AS avg_lead_time
         FROM sales_offer_line sol
         JOIN delivery d ON sol.delivery_uuid = d.uuid
         WHERE d.transport_days IS NOT NULL
         """, nativeQuery = true)
   Double getAverageLeadTime();

   // Group by Year (> 365 days)
   @Query(value = """
          SELECT CAST(EXTRACT(YEAR FROM so.created_at) AS text) AS period,
                 COUNT(DISTINCT so.uuid) AS offers_count
          FROM sales_offer so
          WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
            AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
            AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
            ))
            AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (
                  SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
               )
            ))
            AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (
                  SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
               )
            ))
            AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (
                  SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
               )
            ))
            AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (
                  SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
               )
            ))
          GROUP BY EXTRACT(YEAR FROM so.created_at)
          ORDER BY EXTRACT(YEAR FROM so.created_at)
         """, nativeQuery = true)
   List<Object[]> getOffersOverTimeByYear(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // top country with most offers
   @Query(value = """
         SELECT a.country_code
         FROM sales_offer so
         JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
         JOIN address a ON a.customer_company_uuid = cc.uuid
         WHERE (:startDate IS NULL OR so.created_at >= :startDate)
           AND (:endDate IS NULL OR so.created_at <= :endDate)
           AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
           ))
           -- same for countryCodes, vehicleBrands, etc.
         GROUP BY a.country_code
         ORDER BY COUNT(so.uuid) DESC
         LIMIT 1
         """, nativeQuery = true)
   String findTopCountryWithMostOffers();

   // top 5 salesmen by offers
   @Query(value = """
         SELECT sp.name AS sales_name,
                COUNT(so.uuid) AS offers
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         GROUP BY sp.name
         ORDER BY offers DESC
         LIMIT 5
         """, nativeQuery = true)
   List<Object[]> getTopSalesmenByOffers();

   // offers per salesman overtime (this year)
   @Query(value = """
         SELECT sp.name AS salesman_name,
                to_char(so.created_at, 'Mon') AS month,
                COUNT(so.uuid) AS offers
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         WHERE EXTRACT(YEAR FROM so.created_at) = EXTRACT(YEAR FROM now())
         GROUP BY sp.name, to_char(so.created_at, 'Mon'), EXTRACT(MONTH FROM so.created_at)
         ORDER BY COUNT(so.uuid) DESC
         LIMIT 5
         """, nativeQuery = true)
   List<Object[]> getOffersPerSalesmanOverTimeThisYear();

   @Query(value = """
         SELECT EXTRACT(WEEK FROM s.created_at) AS week,
                COUNT(*) AS offers,
                SUM(p.amount) AS value
         FROM sales_offer s
         JOIN price p ON s.total_price_excluding_vat_uuid = p.uuid
         WHERE s.created_at >= :start AND s.created_at <= :end
         GROUP BY EXTRACT(WEEK FROM s.created_at)
         ORDER BY week
         """, nativeQuery = true)
   List<Object[]> getWeeklySummary(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

   @Query(value = """
         SELECT sp.name AS sales_name,
                COUNT(so.uuid) AS offers,
                SUM(p.amount) AS value
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         GROUP BY sp.name
         ORDER BY value DESC
         LIMIT 5
         """, nativeQuery = true)
   List<Object[]> getTopSalesmen();

   @Query(value = """
         SELECT a.country_code AS country,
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
         LIMIT 5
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

   // Offers per company by country
   @Query("""
         SELECT c.name AS companyName, COUNT(o) AS offerCount
         FROM SalesOfferEntity o
         JOIN o.customerCompany c
         JOIN c.addresses a
         WHERE (:countryCode IS NULL OR a.countryCode = :countryCode)
         GROUP BY c.name
         ORDER BY offerCount DESC
         """)
   List<Object[]> countOffersPerCountry();

   // needed for time filter
   @Query(value = """
         SELECT COUNT(*)
         FROM sales_offer
         WHERE (CAST(:startDate AS timestamp) IS NULL OR created_at >= CAST(:startDate AS timestamp))
           AND (CAST(:endDate   AS timestamp) IS NULL OR created_at <= CAST(:endDate   AS timestamp))
         """, nativeQuery = true)
   long countOffersByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

   // needed for time filter
   @Query(value = """
         SELECT to_char(created_at, 'YYYY-MM') AS month,
                COUNT(*) AS totalOffers
         FROM sales_offer
         WHERE (CAST(:startDate AS timestamp) IS NULL OR created_at >= CAST(:startDate AS timestamp))
           AND (CAST(:endDate   AS timestamp) IS NULL OR created_at <= CAST(:endDate   AS timestamp))
         GROUP BY to_char(created_at, 'YYYY-MM')
         ORDER BY month
         """, nativeQuery = true)
   List<Object[]> countOffersGroupedByMonth(@Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate);

   // List latest offers
   @Query(value = """
         SELECT so.uuid,
                so.reference_id,
                c.name AS customer_name,
                sp.name AS sales_person_name,
                so.status,
                so.expires_at,
                p.amount AS total_value,
                so.currency
         FROM sales_offer so
         JOIN customer_company c ON c.uuid = so.customer_company_uuid
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         ORDER BY so.created_at DESC
         LIMIT :limit
         """, nativeQuery = true)
   List<Object[]> findLatestOffers(@Param("limit") int limit);

   // accepted total value (last 30 days)
   @Query(value = """
         SELECT COALESCE(SUM(p.amount), 0)
         FROM sales_offer so
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         WHERE so.status = 3
           AND so.created_at >= (now() - interval '30 days')
         """, nativeQuery = true)
   Double sumAcceptedLast30Days();

   // offers sent count (last 30 days)
   @Query(value = """
         SELECT COUNT(*)
         FROM sales_offer so
         WHERE so.status = 2
           AND so.created_at >= (now() - interval '30 days')
         """, nativeQuery = true)
   Long countSentLast30Days();

   // accepted count (last 30 days)
   @Query(value = """
         SELECT COUNT(*)
         FROM sales_offer so
         WHERE so.status = 3
           AND so.created_at >= (now() - interval '30 days')
         """, nativeQuery = true)
   Long countAcceptedLast30Days();

   // average time to close for accepted offers
   @Query(value = """
         SELECT AVG(EXTRACT(DAY FROM (updated_at - created_at)))
         FROM sales_offer so
         WHERE so.status = 3
         """, nativeQuery = true)
   Double avgDaysToCloseAccepted();

   // top sales rep (last 30d accepted)
   @Query(value = """
         SELECT sp.name AS sales_person_name,
                SUM(p.amount) AS total
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         WHERE so.status = 3
           AND so.created_at >= (now() - interval '30 days')
         GROUP BY sp.name
         ORDER BY total DESC
         LIMIT 1
         """, nativeQuery = true)
   List<Object[]> topSalesRepAcceptedLast30d();

   // revenue by sales rep (accepted last 30d)
   @Query(value = """
         SELECT sp.name AS sales_person_name,
                SUM(p.amount) AS total
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         WHERE so.status = 3
           AND so.created_at >= (now() - interval '30 days')
         GROUP BY sp.name
         ORDER BY total DESC
         """, nativeQuery = true)
   List<Object[]> revenueBySalesRepLast30d();

   // sent vs accepted per month (last 6 months)
   @Query(value = """
         WITH months AS (
            SELECT to_char(date_trunc('month', now()) - (n || ' months')::interval, 'YYYY-MM') AS ym
            FROM generate_series(0, 5) AS n
         )
         SELECT m.ym AS month,
                (SELECT COUNT(*) FROM sales_offer s
                 WHERE to_char(s.created_at, 'YYYY-MM') = m.ym AND s.status = 2) AS sent,
                (SELECT COUNT(*) FROM sales_offer s
                 WHERE to_char(s.created_at, 'YYYY-MM') = m.ym AND s.status = 3) AS accepted
         FROM months m
         ORDER BY m.ym
         """, nativeQuery = true)
   List<Object[]> sentVsAcceptedLast6Months();

   @Query(value = """
         SELECT
             so.uuid AS salesOfferUuid,
             cc.name AS customerCompanyName,
             a.uuid AS addressUuid,
             a.country_code AS addressCountryCode,
             a.city AS addressCity,
             a.street AS addressStreet,
             a.zip_code AS addressZipCode,
             a.latitude AS addressLatitude,
             a.longitude AS addressLongitude
         FROM sales_offer so
         INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
         LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
         WHERE (:countryIso IS NULL OR UPPER(a.country_code) = UPPER(:countryIso))
           AND (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
           AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
         """, nativeQuery = true)
   List<SalesOfferMapLocationProjection> findAllSalesOfferMapLocations(
         @Param("countryIso") String countryIso,
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate);

   @Query(value = """
         SELECT a.country_code
         FROM sales_offer so
         INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
         LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
         WHERE (CAST(:startDate AS timestamp) IS NULL OR so.created_at >= CAST(:startDate AS timestamp))
           AND (CAST(:endDate   AS timestamp) IS NULL OR so.created_at <= CAST(:endDate   AS timestamp))
         """, nativeQuery = true)
   List<String> GetSalesOfferLocationsByDate(@Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate);

   @Query(value = """
         SELECT a.country_code AS addressCountryCode
         FROM sales_offer so
         INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
         LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
         """, nativeQuery = true)
   List<String> GetSalesOfferLocations();

   @Query("""
         SELECT so
         FROM SalesOfferEntity so
         JOIN FETCH so.customerCompany cc
         LEFT JOIN FETCH cc.addresses a
         WHERE (:countryIso IS NULL OR UPPER(a.countryCode) = UPPER(:countryIso))
           AND (:startDate IS NULL OR so.createdAt >= :startDate)
           AND (:endDate IS NULL OR so.createdAt <= :endDate)
         """)
   List<SalesOfferEntity> findOffersWithAddressByCountryAndDate(
         @Param("countryIso") String countryIso,
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate);

   @Query(value = """
         SELECT
         CASE
               WHEN soo.order_id IS NOT NULL THEN 'Converted Before Expiry'
               WHEN so.expires_at < now() THEN 'Expired Without Conversion'
               ELSE 'Still Active'
         END AS offer_status,
         COUNT(*) AS count,
         ROUND(
               (COUNT(*)::double precision /
               (SELECT COUNT(*)::double precision FROM sales_offer) * 100),
               1
         ) AS percentage
         FROM sales_offer so
         LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
         GROUP BY
         CASE
               WHEN soo.order_id IS NOT NULL THEN 'Converted Before Expiry'
               WHEN so.expires_at < now() THEN 'Expired Without Conversion'
               ELSE 'Still Active'
         END
         """, nativeQuery = true)
   List<Object[]> offerExpirationAnalysis();

   // Offers per Country - PostgreSQL
   @Query(value = """
             SELECT a.country_code AS country,
                    COUNT(DISTINCT so.uuid) AS offers_count
             FROM sales_offer so
             LEFT JOIN customer_company cc ON cc.uuid = so.customer_company_uuid
             LEFT JOIN address a ON a.customer_company_uuid = cc.uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')))
               AND (:countryCodesStr IS NULL OR a.country_code = ANY(string_to_array(:countryCodesStr, ',')))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
                   ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
                   ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN delivery d ON d.uuid = sol.delivery_uuid
                       WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
                   ))
             GROUP BY a.country_code
             ORDER BY offers_count DESC
         """, nativeQuery = true)
   List<Object[]> getOffersPerCountry(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offer value over time - by Day
   @Query(value = """
             SELECT
                 CAST(so.created_at AS DATE) AS period,
                 SUM(p.amount) AS total_offer_value
             FROM sales_offer so
             JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')))
               AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                       SELECT cc.uuid
                       FROM customer_company cc
                       JOIN address a ON a.customer_company_uuid = cc.uuid
                       WHERE a.country_code = ANY(string_to_array(:countryCodesStr, ','))
                   ))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
                   ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
                   ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN delivery d ON d.uuid = sol.delivery_uuid
                       WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
                   ))
             GROUP BY CAST(so.created_at AS DATE)
             ORDER BY CAST(so.created_at AS DATE)
         """, nativeQuery = true)
   List<Object[]> getOffersValueOverTimeByDay(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offer value over time - by Month
   @Query(value = """
             SELECT
                 EXTRACT(YEAR FROM so.created_at)::TEXT || '-' || LPAD(EXTRACT(MONTH FROM so.created_at)::TEXT, 2, '0') AS period,
                 SUM(p.amount) AS total_offer_value
             FROM sales_offer so
             JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')))
               AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                       SELECT cc.uuid
                       FROM customer_company cc
                       JOIN address a ON a.customer_company_uuid = cc.uuid
                       WHERE a.country_code = ANY(string_to_array(:countryCodesStr, ','))
                   ))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
                   ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
                   ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN delivery d ON d.uuid = sol.delivery_uuid
                       WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
                   ))
             GROUP BY EXTRACT(YEAR FROM so.created_at), EXTRACT(MONTH FROM so.created_at)
             ORDER BY EXTRACT(YEAR FROM so.created_at), EXTRACT(MONTH FROM so.created_at)
         """, nativeQuery = true)
   List<Object[]> getOffersValueOverTimeByMonth(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offer value over time - by Year
   @Query(value = """
             SELECT
                 EXTRACT(YEAR FROM so.created_at)::TEXT AS period,
                 SUM(p.amount) AS total_offer_value
             FROM sales_offer so
             JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')))
               AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                       SELECT cc.uuid
                       FROM customer_company cc
                       JOIN address a ON a.customer_company_uuid = cc.uuid
                       WHERE a.country_code = ANY(string_to_array(:countryCodesStr, ','))
                   ))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
                   ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
                   ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN delivery d ON d.uuid = sol.delivery_uuid
                       WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
                   ))
             GROUP BY EXTRACT(YEAR FROM so.created_at)
             ORDER BY EXTRACT(YEAR FROM so.created_at)
         """, nativeQuery = true)
   List<Object[]> getOffersValueOverTimeByYear(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   // Offers per Salesman - PostgreSQL
   @Query(value = """
             SELECT sp.name AS salesPersonName,
                    COUNT(DISTINCT so.uuid) AS offersCount
             FROM sales_offer so
             JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')))
               AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                       SELECT cc.uuid
                       FROM customer_company cc
                       JOIN address a ON a.customer_company_uuid = cc.uuid
                       WHERE a.country_code = ANY(string_to_array(:countryCodesStr, ','))
                   ))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
                   ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN product pr ON pr.uuid = sol.product_uuid
                       WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
                   ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                       SELECT sol.sales_offer_uuid
                       FROM sales_offer_line sol
                       JOIN delivery d ON d.uuid = sol.delivery_uuid
                       WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
                   ))
             GROUP BY sp.name
             ORDER BY offersCount DESC
         """, nativeQuery = true)
   List<Object[]> getOffersPerSalesman(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);

   @Query("SELECT s FROM SalesOfferEntity s WHERE s.expiresAt < CURRENT_DATE AND s.status = 1")
   List<SalesOfferEntity> findExpiredSalesOffers();

   @Query("SELECT s FROM SalesOfferEntity s WHERE s.status = 1 AND s.createdAt < :sevenDaysAgo")
   List<SalesOfferEntity> findPendingSalesOffers(@Param("sevenDaysAgo") LocalDateTime sevenDaysAgo);

   @Query("SELECT s FROM SalesOfferEntity s WHERE s.expiresAt < CURRENT_TIMESTAMP AND s.status = 2")
   List<SalesOfferEntity> findExpiredActiveOffers();

   @Query("SELECT s FROM SalesOfferEntity s LEFT JOIN s.totalPriceExcludingVat p WHERE s.totalPriceExcludingVat IS NOT NULL AND p IS NULL")
   List<SalesOfferEntity> findMissingPrices();

   @Query("SELECT o.status, COUNT(o) FROM SalesOfferEntity o GROUP BY o.status")
   List<Object[]> getOfferStatusCounts();

   @Query("SELECT COUNT(DISTINCT o.salesOffer.uuid) FROM SalesOfferOrderEntity o")
   long countOffersWithOrders();

   @Query(value = "SELECT EXTRACT(DAY FROM (updated_at - created_at)) FROM sales_offer WHERE status = 3", nativeQuery = true)
   List<Integer> getAcceptedOfferLeadTimes();

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o")
   long countTotalOffers();

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (1, 2)")
   long countActiveOffers();

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (3, 4)")
   long countCompletedOffers();

   @Query("SELECT COALESCE(SUM(p.amount), 0) FROM SalesOfferEntity o JOIN o.totalPriceExcludingVat p")
   Double sumTotalOfferValue();

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (1, 2) AND o.createdAt < :thresholdDate")
   long countOpenOffersOlderThan(@Param("thresholdDate") LocalDateTime thresholdDate);

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId")
   long countBySalesman(@Param("salesmanId") String salesmanId);

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.status = 1")
   long countActiveBySalesman(@Param("salesmanId") String salesmanId);

   @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.expiresAt < CURRENT_TIMESTAMP")
   long countExpiredBySalesman(@Param("salesmanId") String salesmanId);

   @Query("SELECT AVG(p.amount) FROM SalesOfferEntity o JOIN o.totalPriceExcludingVat p WHERE o.salesPerson.uuid = :salesmanId")
   Double averageOfferPrice(@Param("salesmanId") String salesmanId);

   @Query("SELECT SUM(p.amount) FROM SalesOfferEntity o JOIN o.totalPriceExcludingVat p WHERE o.salesPerson.uuid = :salesmanId")
   Double totalRevenue(@Param("salesmanId") String salesmanId);

   // ---- JPQL "offersPerMonth" - rewrite to native for Postgres: ----
   @Query(value = """
         SELECT EXTRACT(MONTH FROM o.created_at) AS month, COUNT(*) AS offers
         FROM sales_offer o
         WHERE o.sales_person_uuid = :salesmanId
         GROUP BY EXTRACT(MONTH FROM o.created_at)
         ORDER BY month
         """, nativeQuery = true)
   List<Object[]> offersPerMonth(@Param("salesmanId") String salesmanId);

   // Grouped offers per company with country
   @Query(value = """
         SELECT c.name AS company_name, COUNT(so.uuid) AS offer_count
         FROM sales_offer so
         JOIN customer_company c ON so.customer_company_uuid = c.uuid
         JOIN address a ON a.customer_company_uuid = c.uuid
         WHERE (:countryCode IS NULL OR a.country_code = :countryCode)
         GROUP BY c.name
         ORDER BY offer_count DESC
         """, nativeQuery = true)
   List<Object[]> countSalesOffersPerCompanyByCountry(@Param("countryCode") String countryCode);

   // CompanyMonthlyOffers (by year, month) as native query, then map in
   // DTO-constructor in service layer if needed
   @Query(value = """
          SELECT c.name, EXTRACT(YEAR FROM so.created_at) as year, EXTRACT(MONTH FROM so.created_at) as month, COUNT(so.uuid) as offers
          FROM sales_offer so
          JOIN customer_company c ON so.customer_company_uuid = c.uuid
          JOIN address a ON a.customer_company_uuid = c.uuid
          WHERE a.country_code = :countryCode
          GROUP BY c.name, year, month
          ORDER BY c.name, year, month
         """, nativeQuery = true)
   List<Object[]> countSalesOffersPerCompanyPerMonth(@Param("countryCode") String countryCode);

   @Query(value = """
             SELECT sp.name
             FROM sales_offer so
             JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
             WHERE (:startDate IS NULL OR so.created_at >= :startDate)
               AND (:endDate IS NULL OR so.created_at <= :endDate)
               AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid = ANY(
                 SELECT CAST(value AS uuid) FROM unnest(string_to_array(:salesPersonUuidsStr, ',')) AS value
               ))
               AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                 SELECT cc.uuid
                 FROM customer_company cc
                 JOIN address a ON a.customer_company_uuid = cc.uuid
                 WHERE a.country_code IN (
                     SELECT value FROM unnest(string_to_array(:countryCodesStr, ',')) AS value
                 )
               ))
               AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                 SELECT sol.sales_offer_uuid
                 FROM sales_offer_line sol
                 JOIN product pr ON pr.uuid = sol.product_uuid
                 WHERE pr.brand IN (
                     SELECT value FROM unnest(string_to_array(:vehicleBrandsStr, ',')) AS value
                 )
               ))
               AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                 SELECT sol.sales_offer_uuid
                 FROM sales_offer_line sol
                 JOIN product pr ON pr.uuid = sol.product_uuid
                 WHERE pr.product_type IN (
                     SELECT value FROM unnest(string_to_array(:vehicleTypesStr, ',')) AS value
                 )
               ))
               AND (:incotermsStr IS NULL OR so.uuid IN (
                 SELECT sol.sales_offer_uuid
                 FROM sales_offer_line sol
                 JOIN delivery d ON d.uuid = sol.delivery_uuid
                 WHERE d.incoterm IN (
                     SELECT value FROM unnest(string_to_array(:incotermsStr, ',')) AS value
                 )
               ))
             GROUP BY sp.uuid, sp.name
             ORDER BY COUNT(DISTINCT so.uuid) DESC
             LIMIT 1
         """, nativeQuery = true)
   String findTopSalesPersonNameByOfferCount(
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate,
         @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
         @Param("countryCodesStr") String countryCodesStr,
         @Param("vehicleBrandsStr") String vehicleBrandsStr,
         @Param("vehicleTypesStr") String vehicleTypesStr,
         @Param("incotermsStr") String incotermsStr);
}

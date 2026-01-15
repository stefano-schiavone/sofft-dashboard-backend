package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesPersonRepository extends JpaRepository<SalesPersonEntity, UUID> {

   // Make sure to cast varchar columns to uuid type where necessary in JOINs and
   // WHEREs

   @Query(value = """
         SELECT sp.*
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid::uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid::uuid
         GROUP BY sp.uuid, sp.name, sp.email, sp.phone_number, sp.type, sp.id
         ORDER BY SUM(p.amount) DESC
         LIMIT 1
         """, nativeQuery = true)
   SalesPersonEntity findTopSalesPerson();

   @Query(value = """
         SELECT sp.name
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid::uuid
         WHERE (:startDate IS NULL OR so.created_at >= :startDate)
           AND (:endDate IS NULL OR so.created_at <= :endDate)
           AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid::uuid = ANY(string_to_array(:salesPersonUuidsStr, ',')::uuid[]))
           AND (:countryCodesStr IS NULL OR so.customer_company_uuid::uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code = ANY(string_to_array(:countryCodesStr, ','))
           ))
           AND (:vehicleBrandsStr IS NULL OR so.uuid::uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand = ANY(string_to_array(:vehicleBrandsStr, ','))
           ))
           AND (:vehicleTypesStr IS NULL OR so.uuid::uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type = ANY(string_to_array(:vehicleTypesStr, ','))
           ))
           AND (:incotermsStr IS NULL OR so.uuid::uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm = ANY(string_to_array(:incotermsStr, ','))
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

   List<SalesPersonEntity> findAllByOrderByNameAsc();

   @Query(value = """
           SELECT sp.name AS salesperson_name,
                  COUNT(DISTINCT so.uuid) AS total_offers,
                  COUNT(DISTINCT soo.order_id) AS converted_offers,
                  ROUND(
                     COUNT(DISTINCT soo.order_id)::numeric / NULLIF(COUNT(DISTINCT so.uuid), 0) * 100,
                     1
                  ) AS conversion_rate_percent,
                  AVG(EXTRACT(DAY FROM (so.updated_at - so.created_at))) AS avg_days_to_convert
           FROM sales_offer so
           LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
           LEFT JOIN sales_person sp ON so.sales_person_uuid::uuid = sp.uuid
           GROUP BY sp.name
           ORDER BY conversion_rate_percent DESC
           LIMIT 50
         """, nativeQuery = true)
   List<Object[]> salesPersonPerformanceRanking();

   @Query(value = """
           SELECT
             sp.name AS salesperson_name,
             COUNT(DISTINCT so.uuid) AS total_offers,
             SUM(pb.items_total) AS total_revenue,
             AVG(pb.items_total) AS avg_deal_size,
             ROUND(
                 SUM(pb.items_total) / NULLIF(COUNT(DISTINCT so.uuid), 0),
                 2
             ) AS revenue_per_offer
           FROM sales_offer so
           JOIN price_breakdown pb ON pb.uuid = so.price_breakdown_uuid::uuid
           LEFT JOIN sales_person sp ON so.sales_person_uuid::uuid = sp.uuid
           GROUP BY sp.name
           ORDER BY total_revenue DESC
         """, nativeQuery = true)
   List<Object[]> revenueBySalesPerson();

}

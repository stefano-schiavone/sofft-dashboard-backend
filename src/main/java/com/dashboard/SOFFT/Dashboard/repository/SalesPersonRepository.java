package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesPersonRepository extends JpaRepository<SalesPersonEntity, UUID> {
   @Query(value = """
         SELECT TOP 1
               sp.*
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
         GROUP BY sp.uuid, sp.name, sp.email, sp.phone_number, sp.type, sp.id
         ORDER BY SUM(p.amount) DESC
         """, nativeQuery = true)
   SalesPersonEntity findTopSalesPerson();

   // find top salesman by offer count
   @Query(value = """
         SELECT TOP 1 sp.name
         FROM sales_offer so
         JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
         WHERE (:startDate IS NULL OR so.created_at >= :startDate)
           AND (:endDate IS NULL OR so.created_at <= :endDate)
           AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
           AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
               SELECT cc.uuid
               FROM customer_company cc
               JOIN address a ON a.customer_company_uuid = cc.uuid
               WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
           ))
           AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
           ))
           AND (:vehicleTypesStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN product pr ON pr.uuid = sol.product_uuid
               WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
           ))
           AND (:incotermsStr IS NULL OR so.uuid IN (
               SELECT sol.sales_offer_uuid
               FROM sales_offer_line sol
               JOIN delivery d ON d.uuid = sol.delivery_uuid
               WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
           ))
         GROUP BY sp.uuid, sp.name
         ORDER BY COUNT(DISTINCT so.uuid) DESC;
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
           SELECT TOP 50 sp.name AS salesperson_name,

           COUNT(DISTINCT so.uuid) AS total_offers,
           COUNT(DISTINCT soo.order_id) AS converted_offers,
           ROUND(
                 CAST(COUNT(DISTINCT soo.order_id) AS FLOAT) /
                 NULLIF(COUNT(DISTINCT so.uuid), 0) * 100,
                 1
             ) AS conversion_rate_percent,
           AVG(EXTRACT(DAY FROM (updated_at - created_at))) AS avg_days_to_convert
           FROM sales_offer so
           LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
           LEFT JOIN sales_person sp ON so.sales_person_uuid = sp.uuid
           GROUP BY sp.name
           ORDER BY conversion_rate_percent DESC;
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
           JOIN price_breakdown pb ON so.price_breakdown_uuid = pb.uuid
           LEFT JOIN sales_person sp ON so.sales_person_uuid = sp.uuid
           GROUP BY sp.name
           ORDER BY total_revenue DESC;
         """, nativeQuery = true)
   List<Object[]> revenueBySalesPerson();
}

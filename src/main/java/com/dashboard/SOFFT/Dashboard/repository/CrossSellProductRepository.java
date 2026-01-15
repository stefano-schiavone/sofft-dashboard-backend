package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CrossSellProductRepository extends JpaRepository<CrossSellProductEntity, UUID> {

   // JPQL - entity-based, remains unchanged unless entity fields are renamed/cased
   @Query("SELECT c FROM CrossSellProductEntity c LEFT JOIN c.originalPrice p WHERE c.originalPrice IS NULL OR p.uuid IS NULL")
   List<CrossSellProductEntity> findCrossSellProductsMissingPrice();

   @Query(value = """
         SELECT
             p.type,
             SUM(pr.amount) AS revenue
         FROM sales_offer_line sol
         JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid
         JOIN price pr ON pr.uuid = p.price_uuid
         WHERE sol.status_description = 'Accepted'
         GROUP BY p.type
         ORDER BY revenue DESC
         LIMIT 5
         """, nativeQuery = true)
   List<Object[]> getTopCrossSalesProductsByRevenue();

   @Query(value = """
         SELECT
             p.type,
             COUNT(*) AS quantity
         FROM sales_offer_line sol
         JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid
         WHERE sol.status_description = 'Accepted'
         GROUP BY p.type
         ORDER BY quantity DESC
         LIMIT 5
         """, nativeQuery = true)
   List<Object[]> getTopCrossSalesProductsByQuantity();

   @Query(value = """
         SELECT
             TO_CHAR(sol.created_at, 'YYYY-MM') AS month,
             SUM(pr.amount) AS total_revenue
         FROM sales_offer_line sol
         JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid
         JOIN price pr ON p.price_uuid = pr.uuid
         WHERE sol.status_description = 'Accepted'
         GROUP BY TO_CHAR(sol.created_at, 'YYYY-MM')
         ORDER BY month
         """, nativeQuery = true)
   List<Object[]> getRevenueOverTime();

   @Query(value = """
         SELECT
             date_trunc('month', sol.created_at)::date AS month_start,
             AVG(pr.amount) AS avg_price,
             SUM(pr.amount) AS total_revenue,
             COUNT(*) AS quantity_sold
         FROM sales_offer_line sol
         JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid
         JOIN price pr ON p.price_uuid = pr.uuid
         WHERE sol.status_description = 'Accepted'
           AND p.type = :productType
         GROUP BY date_trunc('month', sol.created_at)
         ORDER BY month_start
         """, nativeQuery = true)
   List<Object[]> getCrossSellProductData(@Param("productType") String productType);
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CrossSellProductRepository extends JpaRepository<CrossSellProductEntity, String> {
    @Query("SELECT c FROM CrossSellProductEntity c LEFT JOIN c.originalPrice p WHERE c.originalPrice IS NULL OR p.uuid IS NULL")
    List<CrossSellProductEntity> findCrossSellProductsMissingPrice();

    @Query(value = "SELECT TOP 5 " +
                    "p.type, " +
                    "SUM(price.amount) AS revenue " +
                    "FROM sales_offer_line sol " +
                    "JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid " +
                    "JOIN price price ON price.uuid = p.price_uuid " +
                    "WHERE sol.status_description = 'Accepted' " +
                    "GROUP BY p.type " +
                    "ORDER BY revenue DESC;", nativeQuery=true)
    public List<Object[]> getTopCrossSalesProductsByRevenue();

    @Query(value = "SELECT TOP 5 " +
               "p.type, " +
               "COUNT(*) AS quantity " +
               "FROM sales_offer_line sol " +
               "JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid " +
               "WHERE sol.status_description = 'Accepted' " +
               "GROUP BY p.type " +
               "ORDER BY quantity DESC;", nativeQuery=true)
    public List<Object[]> getTopCrossSalesProductsByQuantity();

    @Query(value = """
                SELECT
                    FORMAT(s.created_at, 'yyyy-MM') AS month,
                    SUM(price.amount) AS total_revenue
                FROM dbo.sales_offer_line AS s
                JOIN dbo.cross_sell_products AS p ON s.cross_sell_products_uuid = p.uuid
                JOIN dbo.price AS price ON p.price_uuid = price.uuid
                WHERE s.status_description = 'Accepted'
                GROUP BY FORMAT(s.created_at, 'yyyy-MM')
                ORDER BY month;
            """, nativeQuery = true)
    public List<Object[]> getRevenueOverTime();

    @Query(value = """
            SELECT
                DATEFROMPARTS(YEAR(sol.created_at), MONTH(sol.created_at), 1) AS month_start,
                AVG(price.amount) AS avg_price,            
                SUM(price.amount) AS total_revenue,        
                COUNT(*) AS quantity_sold                
            FROM sales_offer_line sol
            JOIN cross_sell_products p ON sol.cross_sell_products_uuid = p.uuid
            JOIN price price ON p.price_uuid = price.uuid
            WHERE sol.status_description = 'Accepted'
              AND p.type = :productType
            GROUP BY YEAR(sol.created_at), MONTH(sol.created_at)
            ORDER BY month_start
            """, nativeQuery = true)
    List<Object[]> getCrossSellProductData(@Param("productType") String productType);
}


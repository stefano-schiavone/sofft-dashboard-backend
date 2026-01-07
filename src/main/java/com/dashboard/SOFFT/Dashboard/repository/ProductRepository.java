package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, String> {

        @Query("SELECT p FROM ProductEntity p WHERE p.vin IS NULL OR p.model IS NULL OR p.status IS NULL")
        List<ProductEntity> findProductsWithMissingFields();

        @Query(value = """
                            SELECT p.*
                            FROM product p
                            WHERE p.mileage < 0 OR p.mileage > 5000000
                        """, nativeQuery = true)
        List<ProductEntity> findProductsWithInvalidMileage();

        @Query("""
                        select distinct p.brand
                        from ProductEntity p
                        where p.brand is not null and trim(p.brand) <> ''
                        """)
        List<String> findDistinctBrands();

        @Query("SELECT p.model, COUNT(p) FROM ProductEntity p WHERE LOWER(p.brand) = LOWER(:brand) GROUP BY"
                        + " p.model")
        List<Object[]> findModelCountsByBrand(@Param("brand") String brand);

        @Query(value = "SELECT TOP 5 p.product_type, p.brand, SUM(price.amount) AS revenue " +
                        "FROM sales_offer_line sol " +
                        "JOIN product p ON sol.product_uuid = p.uuid " +
                        "JOIN price price ON price.uuid = sol.product_price_uuid " +
                        "WHERE sol.status_description = 'Approved' " +
                        "GROUP BY p.product_type, p.brand " +
                        "ORDER BY revenue DESC", nativeQuery = true)
        List<Object[]> getTopFiveProductsByRevenue();

        @Query(value = "SELECT TOP 5 p.product_type, p.brand, COUNT(p.uuid) AS occurrences " +
                        "FROM sales_offer_line sol " +
                        "JOIN cross_sell_products p ON sol.product_uuid = p.uuid " +
                        "WHERE sol.status_description = 'Approved' " +
                        "GROUP BY p.product_type, p.brand " +
                        "ORDER BY occurrences DESC", nativeQuery = true)
        List<Object[]> getTopFiveProductsSales();

        @Query(value = "SELECT " +
                        "CAST(s.created_at AS DATE) AS date, " +
                        "SUM(p.amount) AS total_revenue " +
                        "FROM dbo.sales_offer_line AS s " +
                        "JOIN dbo.price AS p " +
                        "ON s.product_price_uuid = p.uuid " +
                        "WHERE s.status_description = 'Approved' " +
                        "GROUP BY CAST(s.created_at AS DATE) " +
                        "ORDER BY date;", nativeQuery = true)
        List<Object[]> getRevenueOverTime();

        @Query(value = """
                        SELECT
                        p.product_type,
                        COUNT(DISTINCT so.uuid) AS offers_count,
                        COUNT(DISTINCT soo.order_id) AS orders_count,
                        ROUND(
                                CAST(COUNT(DISTINCT soo.order_id) AS FLOAT) /
                                NULLIF(COUNT(DISTINCT so.uuid), 0) * 100,
                                1
                        ) AS conversion_rate_percent,
                        AVG(pr.amount) AS avg_price
                        FROM sales_offer so
                        JOIN sales_offer_line sol ON so.uuid = sol.sales_offer_uuid
                        JOIN product p ON sol.product_uuid = p.uuid
                        LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
                        LEFT JOIN price pr ON sol.product_price_uuid = pr.uuid
                        GROUP BY p.product_type
                        ORDER BY conversion_rate_percent DESC;
                        """, nativeQuery = true)
        List<Object[]> productTypePerformance();
}

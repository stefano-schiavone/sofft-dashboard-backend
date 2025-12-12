package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOfferOrderRepository extends JpaRepository<SalesOfferOrderEntity, String> {

    @Query(value = """
            SELECT TOP 1 a.country_code
            FROM sales_offer_orders soo
            JOIN sales_offer so ON soo.sales_offer_uuid = so.uuid
            JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
            JOIN address a ON a.customer_company_uuid = cc.uuid
            GROUP BY a.country_code
            ORDER BY COUNT(soo.order_id) DESC
            """, nativeQuery = true)
    String findTopCountryWithMostSalesOrders();

    @Query(value = """
            SELECT TOP 1 a.country_code
            FROM sales_offer_orders soo
            JOIN sales_offer so ON soo.sales_offer_uuid = so.uuid
            JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
            JOIN address a ON a.customer_company_uuid = cc.uuid
            JOIN price p ON so.total_price_excluding_vat_uuid = p.uuid
            GROUP BY a.country_code
            ORDER BY SUM(p.amount) DESC
            """, nativeQuery = true)
    String findTopCountryWithHighestRevenue();

    @Query(value = """
            SELECT COUNT(*)
            FROM sales_offer_orders
            WHERE (:startDate IS NULL OR created_at >= :startDate)
              AND (:endDate IS NULL OR created_at <= :endDate)
            """, nativeQuery = true)
    long countOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query(value = """
            SELECT COALESCE(SUM(p.amount), 0)
            FROM sales_offer_orders soo
            JOIN sales_offer so ON so.uuid = soo.sales_offer_uuid
            JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
            WHERE soo.created_at BETWEEN :startDate AND :endDate
            """, nativeQuery = true)
    double calculateRevenueByDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    // Revenue by Status
    @Query(value = """
            SELECT COALESCE(SUM(p.amount), 0)
            FROM sales_offer_orders soo
            JOIN sales_offer so ON so.uuid = soo.sales_offer_uuid
            JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
            WHERE so.status = :status /* <-- FIXED: Use so.status */
            AND soo.created_at BETWEEN :startDate AND :endDate
            """, nativeQuery = true)
    double calculateRevenueByStatusAndDateRange(@Param("status") Integer status,
            @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Count All Time (Pending/Shipped)
    @Query(value = """
            SELECT COUNT(*)
            FROM sales_offer_orders soo
            JOIN sales_offer so ON so.uuid = soo.sales_offer_uuid /* <-- ADDED JOIN */
            WHERE so.status = :status /* <-- FIXED: Use so.status */
            """, nativeQuery = true)
    long countByStatusAllTime(@Param("status") Integer status);

    // Count Since Start Date (Delivered 30d)
    @Query(value = """
            SELECT COUNT(*)
            FROM sales_offer_orders soo
            JOIN sales_offer so ON so.uuid = soo.sales_offer_uuid /* <-- ADDED JOIN */
            WHERE so.status = :status /* <-- FIXED: Use so.status */
            AND soo.created_at >= :startDate
            """, nativeQuery = true)
    long countByStatusSinceStartDate(@Param("status") Integer status, @Param("startDate") LocalDateTime startDate);
    
    @Query(value = """
            SELECT TOP (50) o.order_id
            FROM sales_offer_orders o
            ORDER BY o.created_at DESC
            """, nativeQuery = true)
    List<String> findTop50RecentOrderIds();

    @Query(value = """
            SELECT o FROM SalesOfferOrderEntity o
            LEFT JOIN FETCH o.salesOffer s
            LEFT JOIN FETCH s.customerCompany
            LEFT JOIN FETCH s.salesPerson
            LEFT JOIN FETCH s.totalPriceExcludingVat
            WHERE o.orderId IN :orderIds
            ORDER BY o.createdAt DESC
            """)
    List<SalesOfferOrderEntity> findAllWithDetailsByOrderIds(@Param("orderIds") List<String> orderIds);
}
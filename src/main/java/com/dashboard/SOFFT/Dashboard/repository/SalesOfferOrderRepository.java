package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import java.time.LocalDateTime;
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
    
    @Query(
      value = """
      SELECT COUNT(*) 
      FROM sales_offer_orders 
      WHERE (:startDate IS NULL OR created_at >= :startDate)
        AND (:endDate IS NULL OR created_at <= :endDate)
      """,
      nativeQuery = true
    )
    long countOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    @Query(
      value = """
      SELECT COALESCE(SUM(p.amount), 0)
      FROM sales_offer_orders o
      JOIN sales_offer s ON s.uuid = o.sales_offer_uuid
      JOIN price p ON p.uuid = s.total_price_excluding_vat_uuid
      WHERE (:startDate IS NULL OR o.created_at >= :startDate)
        AND (:endDate IS NULL OR o.created_at <= :endDate)
      """,
      nativeQuery = true
    )
    double calculateRevenueByDateRange(@Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate);
    
    // QUERIES FOR DASHBOARD STATS
    @Query(
      value = """
      SELECT COALESCE(SUM(p.amount), 0)
      FROM sales_offer_orders o
      JOIN sales_offer s ON s.uuid = o.sales_offer_uuid
      JOIN price p ON p.uuid = s.total_price_excluding_vat_uuid
      WHERE s.status = :status 
        AND (:startDate IS NULL OR o.created_at >= :startDate)
        AND (:endDate IS NULL OR o.created_at <= :endDate)
      """,
      nativeQuery = true
    )
    double calculateRevenueByStatusAndDateRange(@Param("status") Integer status, 
                                                @Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * Counts orders based on status.
     */
    @Query(
      value = """
      SELECT COUNT(*) 
      FROM sales_offer_orders o
      JOIN sales_offer s ON s.uuid = o.sales_offer_uuid
      WHERE s.status = :status
      """,
      nativeQuery = true
    )
    long countByStatus(@Param("status") Integer status);

    /**
     * Counts orders by status within specific start date (for "30d" stats).
     */
    @Query(
      value = """
      SELECT COUNT(*) 
      FROM sales_offer_orders o
      JOIN sales_offer s ON s.uuid = o.sales_offer_uuid
      WHERE s.status = :status AND o.created_at >= :startDate
      """,
      nativeQuery = true
    )
    long countByStatusAndStartDate(@Param("status") Integer status, @Param("startDate") LocalDateTime startDate);
}
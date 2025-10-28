package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface SalesOfferOrderRepository extends JpaRepository<SalesOfferOrderEntity, String> {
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
}
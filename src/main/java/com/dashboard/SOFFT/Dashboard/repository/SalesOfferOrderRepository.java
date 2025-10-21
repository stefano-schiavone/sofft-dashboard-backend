package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferOrder;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface SalesOfferOrderRepository extends JpaRepository<SalesOfferOrder, String> {
    @Query("""
        SELECT COUNT(o)
        FROM SalesOfferOrder o
        WHERE (:startDate IS NULL OR o.createdAt >= :startDate)
          AND (:endDate IS NULL OR o.createdAt <= :endDate)
    """)
    long countOrdersByDateRange(@Param("startDate") LocalDateTime startDate,
                                @Param("endDate") LocalDateTime endDate);

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM SalesOfferOrder o
        JOIN o.salesOffer s
        JOIN s.totalPriceExcludingVat p
        WHERE (:startDate IS NULL OR o.createdAt >= :startDate)
          AND (:endDate IS NULL OR o.createdAt <= :endDate)
    """)
    double calculateRevenueByDateRange(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);
}
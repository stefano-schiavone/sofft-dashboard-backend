package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferLine;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOfferLineRepository extends JpaRepository<SalesOfferLine, String> {
    @Query("""
    SELECT COUNT(l)
    FROM SalesOfferLine l
    WHERE (:startDate IS NULL OR l.createdAt >= :startDate)
      AND (:endDate IS NULL OR l.createdAt <= :endDate)
""")
long countLinesByDateRange(@Param("startDate") LocalDateTime startDate,
                           @Param("endDate") LocalDateTime endDate);
}
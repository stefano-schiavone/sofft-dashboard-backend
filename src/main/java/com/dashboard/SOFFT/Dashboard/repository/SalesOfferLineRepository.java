package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOfferLineRepository extends JpaRepository<SalesOfferLineEntity, UUID> {

   List<SalesOfferLineEntity> findByProductIsNotNullAndSalesOfferStatus(Integer status);

   @Query("SELECT sol FROM SalesOfferLineEntity sol LEFT JOIN sol.productPrice p WHERE sol.productPrice IS NULL OR p.uuid IS NULL")
   List<SalesOfferLineEntity> findLinesWithMissingPrice();

   @Query(value = """
         SELECT COUNT(*)
         FROM sales_offer_line
         WHERE (:startDate IS NULL OR created_at >= :startDate)
           AND (:endDate IS NULL OR created_at <= :endDate)
         """, nativeQuery = true)
   long countLinesByDateRange(@Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate);
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.model.SalesOffer;

@Repository
public interface SalesOfferRepository extends JpaRepository<SalesOfferEntity, UUID> {

  // total offers for each salesman
  @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId")
  long countBySalesman(String salesmanId);

  // active offers (status = 1)
  @Query(
      "SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.status"
          + " = 1")
  long countActiveBySalesman(String salesmanId);

  // expired offers
  @Query(
      "SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND"
          + " o.expiresAt < CURRENT_TIMESTAMP")
  long countExpiredBySalesman(String salesmanId);

  // average price
  @Query(
      """
      SELECT AVG(p.amount)
      FROM SalesOfferEntity o
      JOIN o.totalPriceExcludingVat p
      WHERE o.salesPerson.uuid = :salesmanId
      """)
  Double averageOfferPrice(String salesmanId);

  // total revenue
  @Query(
      """
      SELECT SUM(p.amount)
      FROM SalesOfferEntity o
      JOIN o.totalPriceExcludingVat p
      WHERE o.salesPerson.uuid = :salesmanId
      """)
  Double totalRevenue(String salesmanId);

  // offers per month
  @Query(
      """
      SELECT MONTH(o.createdAt), COUNT(o)
      FROM SalesOfferEntity o
      WHERE o.salesPerson.uuid = :salesmanId
      GROUP BY MONTH(o.createdAt)
      ORDER BY MONTH(o.createdAt)
      """)
  List<Object[]> offersPerMonth(String salesmanId);
    // offers per month
    @Query("""
           SELECT MONTH(o.createdAt), COUNT(o)
           FROM SalesOffer o
           WHERE o.salesPerson.uuid = :salesmanId
           GROUP BY MONTH(o.createdAt)
           ORDER BY MONTH(o.createdAt)
           """)
    List<Object[]> offersPerMonth(String salesmanId);

       @Query(
              value = """
              SELECT COUNT(*) 
              FROM sales_offer 
              WHERE (:startDate IS NULL OR created_at >= :startDate)
              AND (:endDate IS NULL OR created_at <= :endDate)
              """,
              nativeQuery = true
              )
       long countOffersByDateRange(@Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate);

       @Query(
              value = """
              SELECT 
                     FORMAT(created_at, 'yyyy-MM') AS month,
                     COUNT(*) AS totalOffers
              FROM sales_offer
              WHERE (:startDate IS NULL OR created_at >= :startDate)
              AND (:endDate IS NULL OR created_at <= :endDate)
              GROUP BY FORMAT(created_at, 'yyyy-MM')
              ORDER BY month
              """,
              nativeQuery = true
              )
              List<Object[]> countOffersGroupedByMonth(
                     @Param("startDate") LocalDateTime startDate,
                     @Param("endDate") LocalDateTime endDate
              );
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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

  // TODO: Fix the following AI code
  // NOTE: It was added just to run the app

  // 🔹 offers per country
  @Query(
      """
      SELECT a.countryCode, COUNT(o)
      FROM SalesOfferEntity o
      JOIN o.customerCompany.addresses a
      GROUP BY a.countryCode
      ORDER BY COUNT(o) DESC
      """)
  List<Object[]> countOffersPerCountry();

  // 🔹 offers per company by country
  @Query(
      """
      SELECT o.customerCompany.name, COUNT(o)
      FROM SalesOfferEntity o
      JOIN o.customerCompany.addresses a
      WHERE a.countryCode = :countryCode
      GROUP BY o.customerCompany.name
      ORDER BY COUNT(o) DESC
      """)
  List<Object[]> countSalesOffersPerCompanyByCountry(String countryCode);

  // 🔹 offers per company per month (mapped to DTO)
  @Query(
"""
    SELECT new com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers(
        o.customerCompany.name,
        YEAR(o.createdAt),
        MONTH(o.createdAt),
        COUNT(o)
    )
    FROM SalesOfferEntity o
    JOIN o.customerCompany.addresses a
    WHERE a.countryCode = :countryCode
    GROUP BY o.customerCompany.name, YEAR(o.createdAt), MONTH(o.createdAt)
    ORDER BY o.customerCompany.name, YEAR(o.createdAt), MONTH(o.createdAt)
""")
  List<CompanyMonthlyOffers> countSalesOffersPerCompanyPerMonth(String countryCode);
}

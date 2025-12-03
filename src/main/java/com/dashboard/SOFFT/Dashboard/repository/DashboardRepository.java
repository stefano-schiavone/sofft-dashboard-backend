package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DashboardRepository extends JpaRepository<SalesOfferEntity, String> {

  // 1) Total offers created in October
  @Query(
      value =
          """
              SELECT COUNT(*)
              FROM sales_offer
              WHERE MONTH(created_at) = 10
          """,
      nativeQuery = true)
  int countOctoberOffers();

  // 2) Total orders created in October
  @Query(
      value =
          """
              SELECT COUNT(*)
              FROM sales_offer_orders
              WHERE MONTH(created_at) = 10
          """,
      nativeQuery = true)
  int countOctoberOrders();

  // 3) Total revenue in October
  @Query(
      value =
          """
              SELECT SUM(p.amount)
              FROM sales_offer so
              JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
              WHERE MONTH(so.created_at) = 10
          """,
      nativeQuery = true)
  Double octoberRevenue();

  // 4) Best performing salesperson in October
  @Query(
      value =
          """
              SELECT TOP 1 sp.name
              FROM sales_offer so
              JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
              WHERE MONTH(so.created_at) = 10
              GROUP BY sp.name
              ORDER BY COUNT(*) DESC
          """,
      nativeQuery = true)
  String bestSalesPersonInOctober();

  // 5) Top country by number of offers in October
  @Query(
      value =
          """
          SELECT TOP 1 a.country_code
          FROM sales_offer so
          JOIN customer_company cc ON cc.uuid = so.customer_company_uuid
          JOIN address a ON a.contact_address_id = cc.company_contact_id
          WHERE MONTH(so.created_at) = 10
          GROUP BY a.country_code
          ORDER BY COUNT(*) DESC
          """,
      nativeQuery = true)
  String topCountryByOffersInOctober();
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DashboardRepository extends JpaRepository<SalesOfferEntity, String> {

    //total offers 
    @Query(
        value = """
            SELECT COUNT(*)
            FROM sales_offer
            WHERE YEAR(created_at) = :year
              AND MONTH(created_at) = :month
        """,
        nativeQuery = true
    )
    int countOffersForMonth(@Param("year") int year, @Param("month") int month);

    //total orders
    @Query(
        value = """
            SELECT COUNT(*)
            FROM sales_offer_orders
            WHERE YEAR(created_at) = :year
              AND MONTH(created_at) = :month
        """,
        nativeQuery = true
    )
    int countOrdersForMonth(@Param("year") int year, @Param("month") int month);

    //total revenue
    @Query(
        value = """
            SELECT SUM(p.amount)
            FROM sales_offer so

            JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
            WHERE YEAR(so.created_at) = :year
              AND MONTH(so.created_at) = :month
        """,
        nativeQuery = true
    )
    Double revenueForMonth(@Param("year") int year, @Param("month") int month);

    // best performing salesman
    @Query(
    value = """
        SELECT TOP 1 sp.name
        FROM sales_offer so
        JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
        WHERE YEAR(so.created_at) = :year
          AND MONTH(so.created_at) = :month
        GROUP BY sp.name
        ORDER BY COUNT(*) DESC
    """,
    nativeQuery = true
    )
    String bestSalesPersonForMonth(@Param("year") int year, @Param("month") int month);

    //top country by number of offers 
    @Query(
    value = """
        SELECT TOP 1 a.country_code
        FROM sales_offer so
        JOIN customer_company cc ON cc.uuid = so.customer_company_uuid
        JOIN address a ON a.contact_address_id = cc.company_contact_id
        WHERE YEAR(so.created_at) = :year
          AND MONTH(so.created_at) = :month
        GROUP BY a.country_code
        ORDER BY COUNT(*) DESC
    """,
    nativeQuery = true
    )
    String topCountryByOffersForMonth(@Param("year") int year, @Param("month") int month);

}

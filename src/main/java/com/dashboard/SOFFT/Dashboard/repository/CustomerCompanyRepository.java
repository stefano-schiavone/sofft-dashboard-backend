package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerCompanyRepository extends JpaRepository<CustomerCompanyEntity, String> {
    @Query("SELECT cc FROM CustomerCompanyEntity cc LEFT JOIN cc.addresses a WHERE a.uuid IS NULL")
    List<CustomerCompanyEntity> findCompaniesWithoutAddress();

    @Query(value = """
            SELECT
            cc.name AS company_name,
            COUNT(DISTINCT so.uuid) AS total_offers,
            COUNT(DISTINCT soo.order_id) AS orders,
            SUM(pb.items_total) AS total_revenue,
            AVG(pb.items_total) AS avg_order_value,
            DATEDIFF(DAY, MIN(so.created_at), MAX(so.created_at)) AS customer_tenure_days
            FROM customer_company cc
            LEFT JOIN sales_offer so ON cc.uuid = so.customer_company_uuid
            LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
            LEFT JOIN price_breakdown pb ON so.price_breakdown_uuid = pb.uuid
            WHERE so.created_at IS NOT NULL
            GROUP BY cc.name, cc.uuid
            ORDER BY total_revenue DESC;
            """, nativeQuery = true)
    public List<Object[]> customerLifeTimeValue();

    @Query(value = """
            SELECT TOP 10
            cc.name AS company_name,
            COUNT(DISTINCT so.uuid) AS total_offers,
            COUNT(DISTINCT soo.order_id) AS successful_orders,
            SUM(pb.items_total) AS total_revenue,
            AVG(pb.items_total) AS avg_order_value,
            MIN(so.created_at) AS first_purchase_date,
            MAX(so.created_at) AS last_purchase_date
            FROM customer_company cc
            LEFT JOIN sales_offer so ON cc.uuid = so.customer_company_uuid
            LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
            LEFT JOIN price_breakdown pb ON so.price_breakdown_uuid = pb.uuid
            WHERE so.created_at IS NOT NULL
            GROUP BY cc.name, cc.uuid
            ORDER BY total_revenue DESC;
               """, nativeQuery = true)

    public List<Object[]> topCustomersByRevenue();

}

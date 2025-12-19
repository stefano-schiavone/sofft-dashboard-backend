package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity, String> {
    @Query(value = """
            SELECT DISTINCT country_code
            FROM address
            WHERE country_code IS NOT NULL
              AND LTRIM(RTRIM(country_code)) <> ''
            """, nativeQuery = true)
    List<String> findDistinctCountryCodes();

    /**
     * NOTE: returns raw UUID strings from the DB. Some rows contain non-UUID values
     * (like "fallback-...") which can't be converted to java.util.UUID
     * automatically.
     * The caller (GeocodeWorker) will validate/convert and skip invalid values.
     */
    @Query(value = """
            SELECT uuid
            FROM address WITH (ROWLOCK, READPAST)
            WHERE geocode_status = 'PENDING' or geocode_status = 'IN_PROGRESS' or geocode_status = 'FAILED'
            """, nativeQuery = true)
    List<String> acquirePendingUuids();

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE address
            SET geocode_status = 'FAILED'
            WHERE uuid = :uuid
            """, nativeQuery = true)
    void markFailed(String uuid, String error);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE address
            SET geocode_status = 'IN_PROGRESS'
            WHERE uuid = :uuid
            """, nativeQuery = true)
    void markInProgress(String uuid);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE address
            SET latitude = :lat,
                longitude = :lon,
                geocode_status = 'SUCCESS'
            WHERE uuid = :uuid
            """, nativeQuery = true)
    void markSuccess(String uuid, double lat, double lon, String provider);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE address
            SET geocode_status = 'PENDING'
            WHERE uuid = :uuid
            """, nativeQuery = true)
    void incrementAttemptAndResetToPending(String uuid, String error);

    @Query(value = """
            SELECT
                a.country_code,
                a.city,
                COUNT(DISTINCT cc.uuid) AS number_of_companies,
                COUNT(DISTINCT so.uuid) AS number_of_offers,
                SUM(pb.items_total) AS total_revenue,
                ROUND(AVG(pb.items_total), 2) AS avg_revenue_per_offer
            FROM address a
            LEFT JOIN customer_company cc ON a.customer_company_uuid = cc.uuid
            LEFT JOIN sales_offer so ON cc.uuid = so.customer_company_uuid
            LEFT JOIN price_breakdown pb ON so.price_breakdown_uuid = pb.uuid
            WHERE a.country_code IS NOT NULL
                AND a.city IS NOT NULL
                AND so.created_at IS NOT NULL
            GROUP BY a.country_code, a.city
            HAVING COUNT(DISTINCT so.uuid) > 0
            ORDER BY total_revenue DESC;
               """, nativeQuery = true)

    public List<Object[]> geographicRevenueDistribution();

    @Query(value = """
            SELECT
                a.country_code,
                a.city,
                COUNT(DISTINCT cc.uuid) AS number_of_companies,
                COUNT(DISTINCT so.uuid) AS number_of_offers,
                SUM(pb.items_total) AS total_revenue,
                ROUND(AVG(pb.items_total), 2) AS avg_revenue_per_offer
            FROM address a
            LEFT JOIN customer_company cc ON a.customer_company_uuid = cc.uuid
            LEFT JOIN sales_offer so ON cc.uuid = so.customer_company_uuid
            LEFT JOIN price_breakdown pb ON so.price_breakdown_uuid = pb.uuid
            WHERE a.country_code IS NOT NULL
                AND a.city IS NOT NULL
                AND so.created_at IS NOT NULL
            GROUP BY a.country_code, a.city
            HAVING COUNT(DISTINCT so.uuid) > 0
            ORDER BY total_revenue DESC;
               """, nativeQuery = true)

    public List<Object[]> price();

    @Query(value = """
            SELECT
                d.incoterm,
                d.transport_days,
                d.price AS shipping_cost,
                p_loading.city AS loading_port,
                p_dest.city AS destination_port,
                a_from.country_code AS origin_country,
                a_to.country_code AS destination_country
            FROM delivery d
            LEFT JOIN shipping s ON d.shipping_uuid = s.uuid
            LEFT JOIN port p_loading ON s.port_of_loading = p_loading.uuid
            LEFT JOIN port p_dest ON s.port_of_destination = p_dest.uuid
            LEFT JOIN address a_from ON d.from_address_uuid = a_from.uuid
            LEFT JOIN address a_to ON d.to_address_uuid = a_to.uuid
            WHERE d.transport_days IS NOT NULL
                AND d.price IS NOT NULL
            ORDER BY d.transport_days DESC;
               """, nativeQuery = true)

    public List<Object[]> deliveryPerformance();

    @Query(value = """
            SELECT
                p_loading.city AS loading_port,
                p_dest.city AS destination_port,
                COUNT(d.uuid) AS shipment_count,
                AVG(d.transport_days) AS avg_days,
                AVG(d.price) AS avg_cost,
                MIN(d.transport_days) AS fastest,
                MAX(d.transport_days) AS slowest
            FROM shipping s
            JOIN port p_loading ON s.port_of_loading = p_loading.uuid
            JOIN port p_dest ON s.port_of_destination = p_dest.uuid
            LEFT JOIN delivery d ON s.uuid = d.shipping_uuid
            WHERE p_loading.city IS NOT NULL
                AND p_dest.city IS NOT NULL
                AND d.uuid IS NOT NULL
            GROUP BY p_loading.city, p_dest.city
            ORDER BY shipment_count DESC;
               """, nativeQuery = true)

    public List<Object[]> portEfficiencyAnalysis();

    @Query(value = """
            SELECT
                a_from.country_code AS from_country,
                a_to.country_code AS to_country,
                COUNT(d.uuid) AS shipments,
                AVG(d.transport_days) AS avg_days,
                AVG(d.price) AS avg_cost,
                SUM(d.price) AS total_cost
            FROM delivery d
            LEFT JOIN address a_from ON d.from_address_uuid = a_from.uuid
            LEFT JOIN address a_to ON d.to_address_uuid = a_to.uuid
            WHERE a_from.country_code IS NOT NULL
                AND a_to.country_code IS NOT NULL
                AND d.price IS NOT NULL
            GROUP BY a_from.country_code, a_to.country_code
            ORDER BY total_cost DESC;
               """, nativeQuery = true)

    public List<Object[]> routeCostAnalysis();
}

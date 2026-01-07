package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import com.dashboard.SOFFT.Dashboard.repository.projection.SalesOfferMapLocationProjection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOfferRepository extends JpaRepository<SalesOfferEntity, UUID> {
      @Query("SELECT s FROM SalesOfferEntity s WHERE s.expiresAt < CURRENT_DATE AND s.status = 1")
      List<SalesOfferEntity> findExpiredSalesOffers();

      @Query("SELECT s FROM SalesOfferEntity s WHERE s.status = 1 AND s.createdAt < :sevenDaysAgo")
      List<SalesOfferEntity> findPendingSalesOffers(LocalDateTime sevenDaysAgo);

      // expired active offers
      @Query("SELECT s FROM SalesOfferEntity s WHERE s.expiresAt < CURRENT_TIMESTAMP AND s.status = 2")
      List<SalesOfferEntity> findExpiredActiveOffers();

      // missing prices
      @Query("SELECT s FROM SalesOfferEntity s LEFT JOIN s.totalPriceExcludingVat p WHERE s.totalPriceExcludingVat IS NOT NULL AND p IS NULL")
      List<SalesOfferEntity> findMissingPrices();

      // Status Breakdown
      @Query("SELECT o.status, COUNT(o) FROM SalesOfferEntity o GROUP BY o.status")
      List<Object[]> getOfferStatusCounts();

      // Conversion Funnel
      @Query("SELECT COUNT(DISTINCT o.salesOffer.uuid) FROM SalesOfferOrderEntity o")
      long countOffersWithOrders();

      // Lead Time Distribution
      @Query(value = """
                  SELECT DATEDIFF(DAY, created_at, updated_at)
                  FROM sales_offer
                  WHERE status = 3
                  """, nativeQuery = true)
      List<Integer> getAcceptedOfferLeadTimes();

      // Total Offers Created (All time)
      @Query("SELECT COUNT(o) FROM SalesOfferEntity o")
      long countTotalOffers();

      // Total Active Offers (Draft + Sent)
      // Assuming 1=Draft, 2=Sent
      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (1, 2)")
      long countActiveOffers();

      // Total Completed Offers (Accepted + Expired)
      // Assuming 3=Accepted, 4=Expired
      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (3, 4)")
      long countCompletedOffers();

      // Total Offer Value
      @Query("""
                  SELECT COALESCE(SUM(p.amount), 0)
                  FROM SalesOfferEntity o
                  JOIN o.totalPriceExcludingVat p
                  """)
      Double sumTotalOfferValue();

      // Stale Offers (Open & Older than X date)
      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.status IN (1, 2) AND o.createdAt < :thresholdDate")
      long countOpenOffersOlderThan(@Param("thresholdDate") LocalDateTime thresholdDate);

      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId")
      long countBySalesman(String salesmanId);

      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.status = 1")
      long countActiveBySalesman(String salesmanId);

      @Query("SELECT COUNT(o) FROM SalesOfferEntity o WHERE o.salesPerson.uuid = :salesmanId AND o.expiresAt < CURRENT_TIMESTAMP")
      long countExpiredBySalesman(String salesmanId);

      @Query("""
                  SELECT AVG(p.amount)
                  FROM SalesOfferEntity o
                  JOIN o.totalPriceExcludingVat p
                  WHERE o.salesPerson.uuid = :salesmanId
                  """)
      Double averageOfferPrice(String salesmanId);

      // Average Offer Value (C)
      @Query(value = """
                  	SELECT AVG(p.amount) AS average_offer_value_c
                  	FROM sales_offer so
                  	JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  		AND (:endDate IS NULL OR so.created_at <= :endDate)
                  		AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  		AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  		))
                  		AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  		))
                  		AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  		))
                  		AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  		))
                  """, nativeQuery = true)
      Double averageOfferValue(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Offers Created
      @Query(value = """
                  	SELECT COUNT(DISTINCT so.uuid)
                  	FROM sales_offer so
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  		AND (:endDate IS NULL OR so.created_at <= :endDate)
                  		AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  		AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  		))
                  		AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  		))
                  		AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  		))
                  		AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  		))
                  """, nativeQuery = true)
      Long offersCreated(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Top Vehicle Category (by value)
      @Query(value = """
                  	SELECT TOP 1
                  		p.type
                  	FROM sales_offer so
                  	JOIN sales_offer_line sol ON sol.sales_offer_uuid = so.uuid
                  	JOIN product p ON p.uuid = sol.product_uuid
                  	JOIN price pr ON pr.uuid = sol.product_price_uuid
                  	JOIN delivery d ON d.uuid = sol.delivery_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  		AND (:endDate IS NULL OR so.created_at <= :endDate)
                  		AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  		AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  		))
                  		AND (:vehicleTypesStr IS NULL OR p.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ',')))
                  		AND (:incotermsStr IS NULL OR d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ',')))
                  	ORDER BY pr.amount DESC
                  """, nativeQuery = true)
      String topVehicleCategoryByValue(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Offers over time
      // Group by Day (<= 30 days)
      @Query(value = """
                  	SELECT CAST(so.created_at AS DATE) AS period,
                            	COUNT(DISTINCT so.uuid) AS offers_count
                  	FROM sales_offer so
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY CAST(so.created_at AS DATE)
                  	ORDER BY period ASC
                  """, nativeQuery = true)
      List<Object[]> getOffersOverTimeByDay(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Group by Month (>31 days & <= 365 days)
      @Query(value = """
                  	SELECT CONCAT(YEAR(so.created_at), '-', RIGHT('0' + CAST(MONTH(so.created_at) AS VARCHAR), 2)) AS period,
                  		COUNT(DISTINCT so.uuid) AS offers_count
                  	FROM sales_offer so
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY YEAR(so.created_at), MONTH(so.created_at)
                  	ORDER BY YEAR(so.created_at), MONTH(so.created_at)
                  """, nativeQuery = true)
      List<Object[]> getOffersOverTimeByMonth(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      @Query(value = """
                  SELECT AVG(d.transport_days) AS avg_lead_time
                  FROM sales_offer_line sol
                  JOIN delivery d ON sol.delivery_uuid = d.uuid
                  WHERE d.transport_days IS NOT NULL
                  """, nativeQuery = true)
      Double getAverageLeadTime();

      // Group by Year (> 365 days)
      @Query(value = """
                  	SELECT CAST(YEAR(so.created_at) AS VARCHAR) AS period,
                            	COUNT(DISTINCT so.uuid) AS offers_count
                  	FROM sales_offer so
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY YEAR(so.created_at)
                  	ORDER BY YEAR(so.created_at)
                  """, nativeQuery = true)
      List<Object[]> getOffersOverTimeByYear(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Offers per Salesman
      @Query(value = """
                  	SELECT sp.name AS salesPersonName,
                            	COUNT(DISTINCT so.uuid) AS offersCount
                  	FROM sales_offer so
                  	JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY sp.name
                  	ORDER BY offersCount DESC
                  """, nativeQuery = true)
      List<Object[]> getOffersPerSalesman(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Offers per Country
      @Query(value = """
                  	SELECT a.country_code AS country,
                            	COUNT(DISTINCT so.uuid) AS offers_count
                  	FROM sales_offer so
                  	LEFT JOIN customer_company cc ON cc.uuid = so.customer_company_uuid
                  	LEFT JOIN address a ON a.customer_company_uuid = cc.uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ',')))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY a.country_code
                  	ORDER BY offers_count DESC
                  """, nativeQuery = true)
      List<Object[]> getOffersPerCountry(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Offer value over time
      // Group by Day (<= 30 days)
      @Query(value = """
                  	SELECT
                  		CAST(so.created_at AS DATE) AS period,
                  		SUM(p.amount) AS total_offer_value
                  	FROM sales_offer so
                  	JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY CAST(so.created_at AS DATE)
                  	ORDER BY CAST(so.created_at AS DATE)
                  """, nativeQuery = true)
      List<Object[]> getOffersValueOverTimeByDay(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Group by Month (>31 days & <= 365 days)
      @Query(value = """
                  	SELECT
                  		CONCAT(YEAR(so.created_at), '-', RIGHT('0' + CAST(MONTH(so.created_at) AS VARCHAR), 2)) AS period,
                  		SUM(p.amount) AS total_offer_value
                  	FROM sales_offer so
                  	JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY YEAR(so.created_at), MONTH(so.created_at)
                  	ORDER BY YEAR(so.created_at), MONTH(so.created_at)
                  """, nativeQuery = true)
      List<Object[]> getOffersValueOverTimeByMonth(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      // Group by Year (> 365 days)
      @Query(value = """
                  	SELECT
                  		CAST(YEAR(so.created_at) AS VARCHAR) AS period,
                  		SUM(p.amount) AS total_offer_value
                  	FROM sales_offer so
                  	JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  	WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                  	AND (:endDate IS NULL OR so.created_at <= :endDate)
                  	AND (:salesPersonUuidsStr IS NULL OR so.sales_person_uuid IN (SELECT value FROM STRING_SPLIT(:salesPersonUuidsStr, ',')))
                  	AND (:countryCodesStr IS NULL OR so.customer_company_uuid IN (
                  			SELECT cc.uuid
                  			FROM customer_company cc
                  			JOIN address a ON a.customer_company_uuid = cc.uuid
                  			WHERE a.country_code IN (SELECT value FROM STRING_SPLIT(:countryCodesStr, ','))
                  	))
                  	AND (:vehicleBrandsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.brand IN (SELECT value FROM STRING_SPLIT(:vehicleBrandsStr, ','))
                  	))
                  	AND (:vehicleTypesStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN product pr ON pr.uuid = sol.product_uuid
                  			WHERE pr.product_type IN (SELECT value FROM STRING_SPLIT(:vehicleTypesStr, ','))
                  	))
                  	AND (:incotermsStr IS NULL OR so.uuid IN (
                  			SELECT sol.sales_offer_uuid
                  			FROM sales_offer_line sol
                  			JOIN delivery d ON d.uuid = sol.delivery_uuid
                  			WHERE d.incoterm IN (SELECT value FROM STRING_SPLIT(:incotermsStr, ','))
                  	))
                  	GROUP BY YEAR(so.created_at)
                  	ORDER BY YEAR(so.created_at)
                  """, nativeQuery = true)
      List<Object[]> getOffersValueOverTimeByYear(
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate,
                  @Param("salesPersonUuidsStr") String salesPersonUuidsStr,
                  @Param("countryCodesStr") String countryCodesStr,
                  @Param("vehicleBrandsStr") String vehicleBrandsStr,
                  @Param("vehicleTypesStr") String vehicleTypesStr,
                  @Param("incotermsStr") String incotermsStr);

      @Query("""
                  SELECT SUM(p.amount)
                  FROM SalesOfferEntity o
                  JOIN o.totalPriceExcludingVat p
                  WHERE o.salesPerson.uuid = :salesmanId
                  """)
      Double totalRevenue(String salesmanId);

      // top country with most offers
      @Query(value = """
                  SELECT TOP 1 a.country_code
                  FROM sales_offer so
                  JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
                  JOIN address a ON a.customer_company_uuid = cc.uuid
                  GROUP BY a.country_code
                  ORDER BY COUNT(so.uuid) DESC
                  """, nativeQuery = true)
      String findTopCountryWithMostOffers();

      // offers per month
      @Query("""
                  SELECT MONTH(o.createdAt), COUNT(o)
                  FROM SalesOfferEntity o
                  WHERE o.salesPerson.uuid = :salesmanId
                  GROUP BY MONTH(o.createdAt)
                  ORDER BY MONTH(o.createdAt)
                  """)
      List<Object[]> offersPerMonth(String salesmanId);

      @Query("""
                  SELECT c.name AS companyName, COUNT(o) AS offerCount
                  FROM SalesOfferEntity o
                  JOIN o.customerCompany c
                  JOIN c.addresses a
                  WHERE (:countryCode IS NULL OR a.countryCode = :countryCode)
                  GROUP BY c.name
                  ORDER BY offerCount DESC
                  """)
      List<Object[]> countSalesOffersPerCompanyByCountry(@Param("countryCode") String countryCode);

      @Query("""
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

      // top 5 salesmen by offers
      @Query(value = """
                  SELECT TOP 5
                      sp.name AS sales_name,
                      COUNT(so.uuid) AS offers
                  FROM sales_offer so
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  GROUP BY sp.name
                  ORDER BY offers DESC
                  """, nativeQuery = true)
      List<Object[]> getTopSalesmenByOffers();

      // offers per salesman overtime
      @Query(value = """
                  SELECT TOP 5
                      sp.name AS salesman_name,
                      FORMAT(so.created_at, 'MMM') AS month,
                      COUNT(so.uuid) AS offers
                  FROM sales_offer so
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  WHERE YEAR(so.created_at) = YEAR(GETDATE())
                  GROUP BY sp.name, FORMAT(so.created_at, 'MMM'), MONTH(so.created_at)
                  ORDER BY COUNT(so.uuid) DESC
                  """, nativeQuery = true)
      List<Object[]> getOffersPerSalesmanOverTimeThisYear();

      @Query(value = """
                  SELECT DATEPART(WEEK, s.created_at) AS week,
                         COUNT(*) AS offers,
                         SUM(p.amount) AS value
                  FROM sales_offer s
                  JOIN price p ON s.total_price_excluding_vat_uuid = p.uuid
                  WHERE s.created_at >= ? AND s.created_at <= ?
                  GROUP BY DATEPART(WEEK, s.created_at)
                  ORDER BY week
                  """, nativeQuery = true)
      List<Object[]> getWeeklySummary(
                  @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

      @Query(value = """
                  SELECT TOP 5
                         sp.name AS sales_name,
                         COUNT(so.uuid) AS offers,
                         SUM(p.amount) AS value
                  FROM sales_offer so
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  GROUP BY sp.name
                  ORDER BY value DESC
                  """, nativeQuery = true)
      List<Object[]> getTopSalesmen();

      @Query(value = """
                  SELECT TOP 5
                         a.country_code AS country,
                         COUNT(so.uuid) AS offers,
                         SUM(p.amount) AS value
                  FROM sales_offer so
                  JOIN sales_offer_line sol ON sol.uuid = so.sales_offer_lines_uuid
                  JOIN product pr ON pr.uuid = sol.product_uuid
                  JOIN location l ON l.uuid = pr.location_uuid
                  JOIN address a ON a.uuid = l.address_uuid
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  GROUP BY a.country_code
                  ORDER BY value DESC
                  """, nativeQuery = true)
      List<Object[]> getTopCountries();

      @Query(value = """
                  SELECT CAST(s.created_at AS DATE) AS day,
                         p.brand AS vehicle_type,
                         COUNT(sol.uuid) AS offers
                  FROM sales_offer_line sol
                  JOIN product p ON sol.product_uuid = p.uuid
                  JOIN sales_offer s ON sol.uuid = s.sales_offer_lines_uuid
                  WHERE s.created_at >= :startDate
                  GROUP BY CAST(s.created_at AS DATE), p.brand
                  ORDER BY day
                  """, nativeQuery = true)
      List<Object[]> getOffersPerVehicleLast30Days(@Param("startDate") LocalDateTime startDate);

      @Query(value = """
                  SELECT COUNT(*) AS total_offers,
                         SUM(p.amount) AS total_value
                  FROM sales_offer so
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  """, nativeQuery = true)
      List<Object[]> getTotalOffersAndValue();

      // @Query(value = """
      // SELECT AVG(d.transport_days) AS avg_lead_time
      // FROM sales_offer_line sol
      // JOIN sales_offer so ON sol.uuid = so.sales_offer_lines_uuid
      // JOIN delivery d ON sol.delivery_uuid = d.uuid
      // WHERE d.transport_days IS NOT NULL
      // """, nativeQuery = true)
      // Double getAverageLeadTime();

      // Offers per company by country
      @Query("""
                  SELECT c.name AS companyName, COUNT(o) AS offerCount
                  FROM SalesOfferEntity o
                  JOIN o.customerCompany c
                  JOIN c.addresses a
                  WHERE (:countryCode IS NULL OR a.countryCode = :countryCode)
                  GROUP BY c.name
                  ORDER BY offerCount DESC
                  """)
      List<Object[]> countOffersPerCountry();

      // needed for time filter
      @Query(value = """
                  SELECT COUNT(*)
                  FROM sales_offer
                  WHERE (:startDate IS NULL OR created_at >= :startDate)
                  AND (:endDate IS NULL OR created_at <= :endDate)
                  """, nativeQuery = true)
      long countOffersByDateRange(
                  @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

      // needed for time filter
      @Query(value = """
                  SELECT
                         FORMAT(created_at, 'yyyy-MM') AS month,
                         COUNT(*) AS totalOffers
                  FROM sales_offer
                  WHERE (:startDate IS NULL OR created_at >= :startDate)
                  AND (:endDate IS NULL OR created_at <= :endDate)
                  GROUP BY FORMAT(created_at, 'yyyy-MM')
                  ORDER BY month
                  """, nativeQuery = true)
      List<Object[]> countOffersGroupedByMonth(
                  @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

      // For the OFFERS KPI DASHBOARD
      // List latest offers
      @Query(value = """
                  SELECT TOP (:limit)
                         so.uuid,
                         so.reference_id,
                         c.name AS customer_name,
                         sp.name AS sales_person_name,
                         so.status,
                         so.expires_at,
                         p.amount AS total_value,
                         so.currency
                  FROM sales_offer so
                  JOIN customer_company c ON c.uuid = so.customer_company_uuid
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  ORDER BY so.created_at DESC
                  """, nativeQuery = true)
      List<Object[]> findLatestOffers(@Param("limit") int limit);

      // accepted total value (last 30 days)
      @Query(value = """
                  SELECT COALESCE(SUM(p.amount), 0)
                  FROM sales_offer so
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  WHERE so.status = 3
                  AND so.created_at >= DATEADD(DAY, -30, GETDATE())
                  """, nativeQuery = true)
      Double sumAcceptedLast30Days();

      // offers sent count (last 30 days)
      @Query(value = """
                  SELECT COUNT(*)
                  FROM sales_offer so
                  WHERE so.status = 2
                  AND so.created_at >= DATEADD(DAY, -30, GETDATE())
                  """, nativeQuery = true)
      Long countSentLast30Days();

      // accepted count (last 30 days)
      @Query(value = """
                  SELECT COUNT(*)
                  FROM sales_offer so
                  WHERE so.status = 3
                  AND so.created_at >= DATEADD(DAY, -30, GETDATE())
                  """, nativeQuery = true)
      Long countAcceptedLast30Days();

      // average time to close for accepted offers
      @Query(value = """
                  SELECT AVG(DATEDIFF(DAY, so.created_at, so.updated_at))
                  FROM sales_offer so
                  WHERE so.status = 3
                  """, nativeQuery = true)
      Double avgDaysToCloseAccepted();

      // top sales rep
      @Query(value = """
                  SELECT TOP 1
                         sp.name AS sales_person_name,
                         SUM(p.amount) AS total
                  FROM sales_offer so
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  WHERE so.status = 3
                  AND so.created_at >= DATEADD(DAY, -30, GETDATE())
                  GROUP BY sp.name
                  ORDER BY total DESC
                  """, nativeQuery = true)
      List<Object[]> topSalesRepAcceptedLast30d();

      // revenue by sales rep ( accepted)
      @Query(value = """
                  SELECT sp.name AS sales_person_name,
                         SUM(p.amount) AS total
                  FROM sales_offer so
                  JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
                  JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
                  WHERE so.status = 3
                  AND so.created_at >= DATEADD(DAY, -30, GETDATE())
                  GROUP BY sp.name
                  ORDER BY total DESC
                  """, nativeQuery = true)
      List<Object[]> revenueBySalesRepLast30d();

      // sent vs Accepted per month (last 6 months)
      @Query(value = """
                  WITH months AS (
                  SELECT FORMAT(DATEADD(MONTH, -n, CAST(GETDATE() AS date)), 'yyyy-MM') AS ym
                  FROM (VALUES (0),(1),(2),(3),(4),(5)) AS t(n)
                  )
                  SELECT m.ym AS month,
                         (SELECT COUNT(*) FROM sales_offer s
                         WHERE FORMAT(s.created_at, 'yyyy-MM') = m.ym AND s.status = 2) AS sent,
                         (SELECT COUNT(*) FROM sales_offer s
                         WHERE FORMAT(s.created_at, 'yyyy-MM') = m.ym AND s.status = 3) AS accepted
                  FROM months m
                  ORDER BY m.ym
                  """, nativeQuery = true)
      List<Object[]> sentVsAcceptedLast6Months();

      @Query(value = """
                  SELECT
                      so.uuid AS salesOfferUuid,
                      cc.name AS customerCompanyName,
                      a.uuid AS addressUuid,
                      a.country_code AS addressCountryCode,
                      a.city AS addressCity,
                      a.street AS addressStreet,
                      a.zip_code AS addressZipCode,
                      a.latitude AS addressLatitude,
                      a.longitude AS addressLongitude
                  FROM sales_offer so
                  INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
                  LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
                  WHERE (:countryIso IS NULL OR UPPER(a.country_code) = UPPER(:countryIso))
                    AND (:startDate IS NULL OR so.created_at >= :startDate)
                    AND (:endDate IS NULL OR so.created_at <= :endDate)
                  """, nativeQuery = true)
      List<SalesOfferMapLocationProjection> findAllSalesOfferMapLocations(
                  @Param("countryIso") String countryIso,
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate);

      @Query(value = """
                  SELECT a.country_code
                  FROM sales_offer so
                  INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
                  LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
                  WHERE (:startDate IS NULL OR so.created_at >= :startDate)
                    AND (:endDate IS NULL OR so.created_at <= :endDate)
                  """, nativeQuery = true)
      List<String> GetSalesOfferLocationsByDate(
                  @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

      @Query(value = """
                  SELECT
                     a.country_code AS addressCountryCode
                     FROM sales_offer so
                     INNER JOIN customer_company cc ON so.customer_company_uuid = cc.uuid
                     LEFT JOIN address a ON a.customer_company_uuid = so.customer_company_uuid
                  """, nativeQuery = true)
      List<String> GetSalesOfferLocations();

      @Query("""
                  SELECT so
                  FROM SalesOfferEntity so
                  JOIN FETCH so.customerCompany cc
                  LEFT JOIN FETCH cc.addresses a
                  WHERE (:countryIso IS NULL OR UPPER(a.countryCode) = UPPER(:countryIso))
                    AND (:startDate IS NULL OR so.createdAt >= :startDate)
                    AND (:endDate IS NULL OR so.createdAt <= :endDate)
                  """)
      List<SalesOfferEntity> findOffersWithAddressByCountryAndDate(
                  @Param("countryIso") String countryIso,
                  @Param("startDate") LocalDateTime startDate,
                  @Param("endDate") LocalDateTime endDate);

      @Query(value="""
                  SELECT 
                  CASE 
                        WHEN soo.order_id IS NOT NULL THEN 'Converted Before Expiry'
                        WHEN so.expires_at < GETDATE() THEN 'Expired Without Conversion'
                        ELSE 'Still Active'
                  END AS offer_status,
                  COUNT(*) AS count,
                  ROUND(
                        CAST(COUNT(*) AS FLOAT) / 
                        (SELECT COUNT(*) FROM sales_offer) * 100, 
                        1
                  ) AS percentage
                  FROM sales_offer so
                  LEFT JOIN sales_offer_orders soo ON so.uuid = soo.sales_offer_uuid
                  GROUP BY 
                  CASE 
                        WHEN soo.order_id IS NOT NULL THEN 'Converted Before Expiry'
                        WHEN so.expires_at < GETDATE() THEN 'Expired Without Conversion'
                        ELSE 'Still Active'
                  END;
                  """, nativeQuery = true)
      public List<Object[]> offerExpirationAnalysis();
}

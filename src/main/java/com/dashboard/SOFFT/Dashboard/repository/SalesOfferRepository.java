package com.dashboard.SOFFT.Dashboard.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers;
import com.dashboard.SOFFT.Dashboard.model.SalesOffer;

@Repository
public interface SalesOfferRepository extends JpaRepository<SalesOffer, UUID> {

    // total offers for each salesman
    @Query("SELECT COUNT(o) FROM SalesOffer o WHERE o.salesPerson.uuid = :salesmanId")
    long countBySalesman(String  salesmanId);

    // active offers (status = 1)
    @Query("SELECT COUNT(o) FROM SalesOffer o WHERE o.salesPerson.uuid = :salesmanId AND o.status = 1")
    long countActiveBySalesman(String salesmanId);

    // expired offers
    @Query("SELECT COUNT(o) FROM SalesOffer o WHERE o.salesPerson.uuid = :salesmanId AND o.expiresAt < CURRENT_TIMESTAMP")
    long countExpiredBySalesman(String salesmanId);

    // average price
    @Query("""
           SELECT AVG(p.amount)
           FROM SalesOffer o
           JOIN o.totalPriceExcludingVat p
           WHERE o.salesPerson.uuid = :salesmanId
           """)
    Double averageOfferPrice(String  salesmanId);

    // total revenue
    @Query("""
           SELECT SUM(p.amount)
           FROM SalesOffer o
           JOIN o.totalPriceExcludingVat p
           WHERE o.salesPerson.uuid = :salesmanId
           """)
    Double totalRevenue(String salesmanId);

    // offers per month
    @Query("""
           SELECT MONTH(o.createdAt), COUNT(o)
           FROM SalesOffer o
           WHERE o.salesPerson.uuid = :salesmanId
           GROUP BY MONTH(o.createdAt)
           ORDER BY MONTH(o.createdAt)
           """)
    List<Object[]> offersPerMonth(String salesmanId);

	// count offers per country
	@Query("""
		SELECT a.countryCode, COUNT(s) 
		FROM SalesOffer s
		JOIN s.customerCompany c
		JOIN c.addresses a
		GROUP BY a.countryCode
		ORDER BY COUNT(s) DESC
	""")
	List<Object[]> countOffersPerCountry();

	// count sales offers per company by country
	@Query("""
			SELECT c.name, MONTH(s.createdAt), COUNT(s)
			FROM SalesOffer s
			JOIN s.customerCompany c
			JOIN c.addresses a
			WHERE a.countryCode = :countryCode
			GROUP BY c.name, MONTH(s.createdAt)
			ORDER BY c.name, MONTH(s.createdAt)
		""")
	List<Object[]> countSalesOffersPerCompanyByCountry(String countryCode);	

	// count sales offers per company per month for a specific country
	@Query("""
		SELECT new com.dashboard.SOFFT.Dashboard.dto.CompanyMonthlyOffers(
			c.name,
			YEAR(s.createdAt),
			MONTH(s.createdAt),
			COUNT(s)
		)
		FROM SalesOffer s
		JOIN s.customerCompany c
		JOIN c.addresses a
		WHERE a.countryCode = :countryCode
		GROUP BY c.name, YEAR(s.createdAt), MONTH(s.createdAt)
		ORDER BY YEAR(s.createdAt), MONTH(s.createdAt), COUNT(s) DESC
	""")
	List<CompanyMonthlyOffers> countSalesOffersPerCompanyPerMonth(String countryCode);
}

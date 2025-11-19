// package com.dashboard.SOFFT.Dashboard.repository;

// import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.stereotype.Repository;

// @Repository
// public interface DashboardRepository extends JpaRepository<SalesOfferEntity, String> {

//     // ------------------------------------------
//     // 1. TOTALS FOR OCTOBER
//     // ------------------------------------------
//     @Query("""
//         SELECT 
//             COALESCE(SUM(p.totalPrice), 0) AS revenue,
//             COUNT(o) AS offers,
//             COUNT(DISTINCT o.referenceId) AS orders, 
//             (SELECT COUNT(l) 
//              FROM SalesOfferLineEntity l 
//              WHERE MONTH(l.createdAt) = 10) AS lines
//         FROM SalesOfferEntity o
//         LEFT JOIN o.priceBreakdown pb
//         LEFT JOIN pb.totalPrice p
//         WHERE MONTH(o.createdAt) = 10
//     """)
//     Object[] fetchOctoberTotals();

//     // ------------------------------------------
//     // 2. BEST SALESMAN IN OCTOBER
//     // ------------------------------------------
//     @Query("""
//         SELECT sp.name
//         FROM SalesOfferEntity o
//         JOIN o.salesPerson sp
//         WHERE MONTH(o.createdAt) = 10
//         GROUP BY sp.name
//         ORDER BY COUNT(o) DESC
//     """)
//     String findBestSalesmanForOctober();

//     // ------------------------------------------
//     // 3. TOP COUNTRY BY REVENUE IN OCTOBER
//     // ------------------------------------------
//     @Query("""
//         SELECT cc.countryCode
//         FROM SalesOfferEntity o
//         JOIN o.customerCompany cc
//         JOIN o.priceBreakdown pb
//         JOIN pb.totalPrice tp
//         WHERE MONTH(o.createdAt) = 10
//         GROUP BY cc.countryCode
//         ORDER BY SUM(tp.totalPrice) DESC
//     """)
//     String findTopCountryByRevenueOctober();

//     // ------------------------------------------
//     // 4. TOP COUNTRY BY NUMBER OF OFFERS
//     // ------------------------------------------
//     @Query("""
//         SELECT cc.countryCode
//         FROM SalesOfferEntity o
//         JOIN o.customerCompany cc
//         WHERE MONTH(o.createdAt) = 10
//         GROUP BY cc.countryCode
//         ORDER BY COUNT(o) DESC
//     """)
//     String findTopCountryByOffersOctober();
// }

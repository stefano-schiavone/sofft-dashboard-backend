package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesPersonRepository extends JpaRepository<SalesPersonEntity, UUID> {
  @Query(
      value =
          "SELECT TOP 1 sp.* "
              + "FROM sales_person sp "
              + "JOIN ( "
              + "   SELECT sales_person_uuid, COUNT(*) AS offer_count "
              + "   FROM sales_offer "
              + "   GROUP BY sales_person_uuid "
              + ") AS offer_counts ON sp.uuid = offer_counts.sales_person_uuid "
              + "ORDER BY offer_counts.offer_count DESC",
      nativeQuery = true)
  SalesPerson findTopSalesPerson();

  List<SalesPerson> findAllByOrderByNameAsc();
}

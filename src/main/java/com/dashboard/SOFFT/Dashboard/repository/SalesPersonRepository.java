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
  @Query(value = """
      SELECT TOP 1
            sp.*
      FROM sales_offer so
      JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
      JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
      GROUP BY sp.uuid, sp.name, sp.email, sp.phone_number, sp.type, sp.id
      ORDER BY SUM(p.amount) DESC
      """, nativeQuery = true)
  SalesPersonEntity findTopSalesPerson();

  @Query(value = """
      SELECT TOP 1 sp.name
      FROM sales_offer so
      JOIN sales_person sp ON sp.uuid = so.sales_person_uuid
      JOIN price p ON p.uuid = so.total_price_excluding_vat_uuid
      GROUP BY sp.uuid, sp.name
      ORDER BY SUM(p.amount) DESC
      """, nativeQuery = true)
  String findTopSalesPersonName();

  List<SalesPersonEntity> findAllByOrderByNameAsc();
}

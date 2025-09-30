package com.dashboard.SOFFT.Dashboard.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;

public interface SalesPersonRepository extends JpaRepository<SalesPerson, UUID>{
    @Query(value = "SELECT sp.* " + 
           "FROM sales_person as sp " + 
           "Join sales_offer so ON sp.uuid = so.salesPerson_uuid " +
           "GROUP BY sp.id" + 
            "ORDER BY COUNT(so.id) DESC " +
            "TOP 1", nativeQuery = true) 
            SalesPerson findTopSalesPerson();

}

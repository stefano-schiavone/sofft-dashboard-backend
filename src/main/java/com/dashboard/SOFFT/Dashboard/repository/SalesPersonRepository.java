package com.dashboard.SOFFT.Dashboard.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;

public interface SalesPersonRepository extends JpaRepository<SalesPerson, UUID>{
    @Query(value = "SELECT TOP 1 sp.* " + 
           "FROM sales_person as sp " + 
           "Join sales_offer so ON sp.uuid = so.salesPersons_uuid " +
           "GROUP BY sp.uuid " + 
           "ORDER BY COUNT(so.uuid) DESC", nativeQuery = true) 
            SalesPerson findTopSalesPerson();

}

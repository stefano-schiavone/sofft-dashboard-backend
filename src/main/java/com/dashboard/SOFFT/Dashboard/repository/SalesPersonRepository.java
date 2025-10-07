package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

<<<<<<< HEAD
@Repository
public interface SalesPersonRepository extends JpaRepository<SalesPerson, String> {
=======
public interface SalesPersonRepository extends JpaRepository<SalesPerson, UUID>{
    @Query(value = "SELECT TOP 1 sp.* " + 
           "FROM sales_person as sp " + 
           "Join sales_offer so ON sp.uuid = so.salesPersons_uuid " +
           "GROUP BY sp.uuid " + 
           "ORDER BY COUNT(so.uuid) DESC", nativeQuery = true) 
            SalesPerson findTopSalesPerson();
>>>>>>> b5a0892afe8a6a8426c9d5e535c91c5492732ad7

}

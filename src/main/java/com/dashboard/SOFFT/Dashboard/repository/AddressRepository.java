package com.dashboard.SOFFT.Dashboard.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.dashboard.SOFFT.Dashboard.model.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {
    @Query(value = "SELECT a, COUNT(s) as salesOfferCout" +
                   "FROM address a" +
                   "JOIN customer_company c ON c.uuid = a.uuid" +
                   "JOIN sales_offer so ON so.uuid = c.uuid" + 
                   "GROUP BY a" + 
                   "ORDER BY salesOfferCount DESC" +
                   "TOP 1", 
        nativeQuery=true) Address findCountryWithMaxSalesOrders();
}

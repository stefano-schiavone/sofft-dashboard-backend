package com.dashboard.SOFFT.Dashboard.repository;

import java.util.List;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, String> {
    // Get all incoterm list
    @Query(value = """
        SELECT DISTINCT d.incoterm
        FROM delivery d
        WHERE d.incoterm IS NOT NULL
        ORDER BY d.incoterm ASC
    """, nativeQuery = true)
    List<String> findAllIncoterms();
    List<DeliveryEntity> findByFromAddressIsNullOrToAddressIsNullOrShippingIsNull();

}

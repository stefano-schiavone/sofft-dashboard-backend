package com.dashboard.SOFFT.Dashboard.repository;

import java.util.List;
import java.util.UUID;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, UUID> {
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

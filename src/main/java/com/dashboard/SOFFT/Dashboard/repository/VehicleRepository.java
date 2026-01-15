package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<ProductEntity, UUID> {
   @Query("SELECT DISTINCT p.productType FROM ProductEntity p WHERE p.productType IS NOT NULL")
   List<String> findDistinctProductTypes();

   @Query("""
             SELECT new com.dashboard.SOFFT.Dashboard.dto.VehicleInfo(
                 p.brand, p.model, p.mileage, p.productType, p.status, a.countryCode
             )
             FROM ProductEntity p
             JOIN p.location l
             JOIN l.address a
             WHERE (:type IS NULL OR p.productType = :type)
         """)
   List<VehicleInfo> findVehiclesByType(@Param("type") String type);
}

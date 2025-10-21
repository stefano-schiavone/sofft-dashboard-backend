package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.dto.VehicleInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import com.dashboard.SOFFT.Dashboard.model.Product;

public interface VehicleRepository extends JpaRepository<Product,String>{
    @Query("SELECT DISTINCT p.productType FROM Product p WHERE p.productType IS NOT NULL")
    List<String> findDistinctProductTypes();

    @Query("""
        SELECT new com.dashboard.SOFFT.Dashboard.dto.VehicleInfo(
            p.brand, p.model, p.mileage, p.productType, p.status, a.countryCode
        )
        FROM Product p
        JOIN p.location l
        JOIN l.address a
        WHERE (:type IS NULL OR p.productType = :type)
    """)
    List<VehicleInfo> findVehiclesByType(@Param("type") String type);
}

package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.SellerEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SellerRepository extends JpaRepository<SellerEntity, String> {
    @Query(value = """
                SELECT s.*
                FROM seller s
                LEFT JOIN depot d ON d.depot_id = s.depot_id
                WHERE s.depot_id IS NOT NULL 
                  AND d.uuid IS NULL
            """, nativeQuery = true)
    List<SellerEntity> findSellersWithInvalidDepot();
}

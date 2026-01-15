package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.PortEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PortRepository extends JpaRepository<PortEntity, UUID> {
   @Query(value = """
             SELECT p.*
             FROM port p
             WHERE p.country_code IS NULL OR p.country_code = ''
         """, nativeQuery = true)
   List<PortEntity> findPortsWithMissingCountryCode();
}

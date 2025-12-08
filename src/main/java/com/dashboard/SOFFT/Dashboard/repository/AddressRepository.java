package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity, String> {
   @Query(value = """
         SELECT DISTINCT country_code
         FROM address
         WHERE country_code IS NOT NULL
           AND LTRIM(RTRIM(country_code)) <> ''
         """, nativeQuery = true)
   List<String> findDistinctCountryCodes();

   /**
    * NOTE: returns raw UUID strings from the DB. Some rows contain non-UUID values
    * (like "fallback-...") which can't be converted to java.util.UUID
    * automatically.
    * The caller (GeocodeWorker) will validate/convert and skip invalid values.
    */
   @Query(value = """
         SELECT uuid
         FROM address WITH (ROWLOCK, READPAST)
         WHERE geocode_status = 'PENDING' or geocode_status = 'IN_PROGRESS' or geocode_status = 'FAILED'
         """, nativeQuery = true)
   List<String> acquirePendingUuids();

   @Modifying
   @Transactional
   @Query(value = """
         UPDATE address
         SET geocode_status = 'FAILED'
         WHERE uuid = :uuid
         """, nativeQuery = true)
   void markFailed(String uuid, String error);

   @Modifying
   @Transactional
   @Query(value = """
         UPDATE address
         SET latitude = :lat,
             longitude = :lon,
             geocode_status = 'IN_PROGRESS'
         WHERE uuid = :uuid
         """, nativeQuery = true)
   void markInProgress(String uuid);

   @Modifying
   @Transactional
   @Query(value = """
         UPDATE address
         SET latitude = :lat,
             longitude = :lon,
             geocode_status = 'SUCCESS'
         WHERE uuid = :uuid
         """, nativeQuery = true)
   void markSuccess(String uuid, double lat, double lon, String provider);

   @Modifying
   @Transactional
   @Query(value = """
         UPDATE address
         SET geocode_status = 'PENDING'
         WHERE uuid = :uuid
         """, nativeQuery = true)
   void incrementAttemptAndResetToPending(String uuid, String error);
}

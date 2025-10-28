package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<AddressEntity, String> {
  @Query(
      """
      SELECT DISTINCT a.countryCode
      FROM AddressEntity a
      WHERE a.countryCode IS NOT NULL AND TRIM(a.countryCode) <> ''
      """)
  List<String> findDistinctCountryCodes();
}

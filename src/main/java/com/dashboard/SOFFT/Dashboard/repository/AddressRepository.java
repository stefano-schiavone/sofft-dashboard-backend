package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.model.Address;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface AddressRepository extends JpaRepository<Address, String> {
    @Query("""
        SELECT DISTINCT a.countryCode
        FROM Address a
        WHERE a.countryCode IS NOT NULL AND TRIM(a.countryCode) <> ''
        """)
    List<String> findDistinctCountryCodes();
}

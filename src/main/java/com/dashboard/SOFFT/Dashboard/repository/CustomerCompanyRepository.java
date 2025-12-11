package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerCompanyRepository extends JpaRepository<CustomerCompanyEntity, String> {
    @Query("SELECT cc FROM CustomerCompanyEntity cc LEFT JOIN cc.addresses a WHERE a.uuid IS NULL")
    List<CustomerCompanyEntity> findCompaniesWithoutAddress();

}

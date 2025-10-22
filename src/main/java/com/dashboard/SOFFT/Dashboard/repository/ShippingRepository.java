package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.ShippingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShippingRepository extends JpaRepository<ShippingEntity, String> {}


package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRepository extends JpaRepository<DeliveryEntity, String> {
    List<DeliveryEntity> findByFromAddressIsNullOrToAddressIsNullOrShippingIsNull();

}

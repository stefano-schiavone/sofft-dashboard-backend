package com.dashboard.SOFFT.Dashboard.repository;

import com.dashboard.SOFFT.Dashboard.repository.entity.DiscountEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DiscountRepository extends JpaRepository<DiscountEntity, String> {
    @Query("SELECT d FROM DiscountEntity d LEFT JOIN d.price p WHERE d.price IS NULL OR p.uuid IS NULL")
    List<DiscountEntity> findDiscountsWithMissingPrice();

}

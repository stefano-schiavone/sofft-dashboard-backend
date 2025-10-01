package com.dashboard.SOFFT.Dashboard.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dashboard.SOFFT.Dashboard.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {
}

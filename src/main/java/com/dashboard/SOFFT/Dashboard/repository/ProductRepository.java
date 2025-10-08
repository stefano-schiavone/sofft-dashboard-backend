package com.dashboard.SOFFT.Dashboard.repository;


import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dashboard.SOFFT.Dashboard.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("""
           select distinct p.brand 
           from Product p 
           where p.brand is not null and trim(p.brand) <> ''
           """)
    List<String> findDistinctBrands();

    @Query("SELECT p.model, COUNT(p) FROM Product p WHERE LOWER(p.brand) = LOWER(:brand) GROUP BY p.model")
    List<Object[]> findModelCountsByBrand(@Param("brand") String brand);
}
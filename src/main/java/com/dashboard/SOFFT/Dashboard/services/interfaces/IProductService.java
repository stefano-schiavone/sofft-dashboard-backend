package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.List;
import java.util.UUID;

import com.dashboard.SOFFT.Dashboard.model.Product;

public interface IProductService {
    List<Product> get();
    List<String> getDistinctBrands();
    List<Object[]> getModelCountsByBrand(String brand);
    Product getById(UUID id);
    List<Object[]> getTopCrossSalesProductsByRevenue();
    List<Object[]> getTopCrossSalesProductsByQuantity();
    List<Object[]> getRevenueOverTime();
    List<Object[]> getCrossSellProductData(String product);
}

package com.dashboard.SOFFT.Dashboard.services.interfaces;

import java.util.List;

import com.dashboard.SOFFT.Dashboard.model.Product;

public interface IProductService {
    List<Product> get();

    Product getById(String id);
}

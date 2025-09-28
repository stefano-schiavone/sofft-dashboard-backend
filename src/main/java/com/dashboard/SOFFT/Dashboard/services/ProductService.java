package com.dashboard.SOFFT.Dashboard.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.model.Product;
import com.dashboard.SOFFT.Dashboard.repository.ProductRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IProductService;

import lombok.AllArgsConstructor;


// Service handles all the products related data
@Service
@AllArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;

    public List<Product> get() {
        return productRepository.findAll();
    }

    public Product getById(String id) {
        Product returnProduct = productRepository.getReferenceById(id);
        return returnProduct;
    }
}

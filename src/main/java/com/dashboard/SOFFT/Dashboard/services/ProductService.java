package com.dashboard.SOFFT.Dashboard.services;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Comparator;

import org.springframework.stereotype.Service;

import com.dashboard.SOFFT.Dashboard.model.Product;
import com.dashboard.SOFFT.Dashboard.repository.ProductRepository;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IProductService;

import lombok.AllArgsConstructor;



@Service
@AllArgsConstructor
public class ProductService implements IProductService {

    private final ProductRepository productRepository;

    @Override
    public List<Product> get() {
        return productRepository.findAll();
    }
    @Override
    public List<String> getDistinctBrands() {
            return productRepository.findDistinctBrands().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .sorted(Comparator.comparing(String::toString, String.CASE_INSENSITIVE_ORDER))
                    .collect(Collectors.toList());
        }
        
    public Product getById(UUID id) {
        Product returnProduct = productRepository.getReferenceById(id.toString());
        return returnProduct;
    }
    @Override
    public List<Object[]> getModelCountsByBrand(String brand) {
        return productRepository.findModelCountsByBrand(brand);
    }
    
}

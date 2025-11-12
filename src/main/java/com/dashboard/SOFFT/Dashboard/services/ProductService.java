package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.model.Product;
import com.dashboard.SOFFT.Dashboard.repository.CrossSellProductRepository;
import com.dashboard.SOFFT.Dashboard.repository.ProductRepository;
import com.dashboard.SOFFT.Dashboard.repository.mapper.ProductMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.IProductService;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

  private final ProductRepository productRepository;
  private final ProductMapper productMapper;
  private final CrossSellProductRepository crossSellProductRepo;

  @Override
  public List<Product> get() {
    return productMapper.toModel(productRepository.findAll());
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
    Product returnProduct =
        productMapper.toModel(productRepository.getReferenceById(id.toString()));
    return returnProduct;
  }

  @Override
  public List<Object[]> getModelCountsByBrand(String brand) {
    return productRepository.findModelCountsByBrand(brand);
  }

  @Override
  public List<Object[]> getTopCrossSalesProductsByRevenue() {
    return crossSellProductRepo.getTopCrossSalesProductsByRevenue();
  }

  @Override
  public List<Object[]> getTopCrossSalesProductsByQuantity(){
    return crossSellProductRepo.getTopCrossSalesProductsByQuantity();
  }

  @Override
  public List<Object[]> getRevenueOverTime(){
    return crossSellProductRepo.getRevenueOverTime();
  }

  @Override
  public List<Object[]> getCrossSellProductData(String product){
    return crossSellProductRepo.getCrossSellProductData(product);
  }
}

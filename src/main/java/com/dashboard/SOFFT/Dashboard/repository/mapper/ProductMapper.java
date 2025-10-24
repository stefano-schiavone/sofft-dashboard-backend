package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Product;
import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Product (model) and ProductEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {LocationMapper.class, SellerMapper.class, DepotMapper.class})
public interface ProductMapper {

  ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

  // Entity -> Model
  Product toModel(ProductEntity entity);

  List<Product> toModel(List<ProductEntity> entities);

  // Model -> Entity
  ProductEntity toEntity(Product model);

  List<ProductEntity> toEntity(List<Product> models);
}

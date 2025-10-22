package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Seller;
import com.dashboard.SOFFT.Dashboard.repository.entity.SellerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Seller (model) and SellerEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {AddressMapper.class, SalesPersonMapper.class} // nested mappers
    )
public interface SellerMapper {

  SellerMapper INSTANCE = Mappers.getMapper(SellerMapper.class);

  // Entity -> Model
  Seller toModel(SellerEntity entity);

  // Model -> Entity
  SellerEntity toEntity(Seller model);
}

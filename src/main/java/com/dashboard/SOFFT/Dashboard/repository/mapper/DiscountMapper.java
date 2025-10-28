package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Discount;
import com.dashboard.SOFFT.Dashboard.repository.entity.DiscountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Discount (model) and DiscountEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {PriceMapper.class} // nested Price mapping
    )
public interface DiscountMapper {

  DiscountMapper INSTANCE = Mappers.getMapper(DiscountMapper.class);

  // Entity -> Model
  Discount toModel(DiscountEntity entity);

  // Model -> Entity
  DiscountEntity toEntity(Discount model);
}

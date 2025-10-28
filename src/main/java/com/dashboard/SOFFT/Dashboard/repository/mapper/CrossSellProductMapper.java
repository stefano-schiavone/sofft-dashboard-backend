package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.CrossSellProduct;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between CrossSellProduct (model) and CrossSellProductEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {PriceMapper.class, SalesOfferLineMapper.class} // nested mapping
    )
public interface CrossSellProductMapper {

  CrossSellProductMapper INSTANCE = Mappers.getMapper(CrossSellProductMapper.class);

  // Entity -> Model
  CrossSellProduct toModel(CrossSellProductEntity entity);

  // Model -> Entity
  CrossSellProductEntity toEntity(CrossSellProduct model);
}

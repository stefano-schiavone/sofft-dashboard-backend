package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.CrossSellProduct;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between CrossSellProduct (model) and CrossSellProductEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    // BUG: It doesn't include SalesOfferLine
    // NOTE: Map ID if needed (Maybe)
    uses = {PriceMapper.class, DiscountMapper.class
      // SalesOfferLineMapper.class
    })
public interface CrossSellProductMapper {

  CrossSellProductMapper INSTANCE = Mappers.getMapper(CrossSellProductMapper.class);

  // Entity -> Model
  CrossSellProduct toModel(CrossSellProductEntity entity);

  // Model -> Entity
  CrossSellProductEntity toEntity(CrossSellProduct model);
}

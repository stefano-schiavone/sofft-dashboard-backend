package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOffer;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between SalesOffer (model) and SalesOfferEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {
      DiscountMapper.class,
      CustomerCompanyMapper.class,
      SalesOfferLineMapper.class,
      SalesPersonMapper.class,
      PriceMapper.class,
      PriceBreakdownMapper.class
    })
public interface SalesOfferMapper {

  SalesOfferMapper INSTANCE = Mappers.getMapper(SalesOfferMapper.class);

  // Entity -> Model
  SalesOffer toModel(SalesOfferEntity entity);

  // Model -> Entity
  SalesOfferEntity toEntity(SalesOffer model);
}

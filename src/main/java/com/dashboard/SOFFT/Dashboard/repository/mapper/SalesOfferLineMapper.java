package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferLine;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between SalesOfferLine (model) and SalesOfferLineEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {
      ProductMapper.class,
      PriceMapper.class,
      DeliveryMapper.class,
      CrossSellProductMapper.class,
      CustomerCompanyMapper.class,
      PriceBreakdownMapper.class
    })
public interface SalesOfferLineMapper {

  SalesOfferLineMapper INSTANCE = Mappers.getMapper(SalesOfferLineMapper.class);

  // Entity -> Model
  SalesOfferLine toModel(SalesOfferLineEntity entity);

  // Model -> Entity
  SalesOfferLineEntity toEntity(SalesOfferLine model);
}

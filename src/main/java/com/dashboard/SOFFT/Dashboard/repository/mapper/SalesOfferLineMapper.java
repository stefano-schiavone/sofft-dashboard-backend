package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferLine;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/** Maps between SalesOfferLine (model) and SalesOfferLineEntity (JPA entity) */
// BUG: Doesn't include Product, it would be a circular dependancy
// NOTE: If needed, map the ID
@Mapper(
    componentModel = "spring",
    uses = {
      ProductMapper.class,
      PriceMapper.class,
      DeliveryMapper.class,
      CustomerCompanyMapper.class,
      PriceBreakdownMapper.class,
      DiscountMapper.class
    })
public interface SalesOfferLineMapper {

  SalesOfferLineMapper INSTANCE = Mappers.getMapper(SalesOfferLineMapper.class);

  // Entity -> Model
  @Mapping(target = "salesOffer", ignore = true)
  SalesOfferLine toModel(SalesOfferLineEntity entity);

  // Model -> Entity
  @Mapping(target = "salesOffer", ignore = true)
  SalesOfferLineEntity toEntity(SalesOfferLine model);
}

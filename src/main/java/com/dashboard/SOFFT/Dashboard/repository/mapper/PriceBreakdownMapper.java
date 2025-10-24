package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.PriceBreakdown;
import com.dashboard.SOFFT.Dashboard.repository.entity.PriceBreakdownEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between PriceBreakdown (model) and PriceBreakdownEntity (JPA entity) */
@Mapper(componentModel = "spring")
public interface PriceBreakdownMapper {

  PriceBreakdownMapper INSTANCE = Mappers.getMapper(PriceBreakdownMapper.class);

  // Entity -> Model
  PriceBreakdown toModel(PriceBreakdownEntity entity);

  // Model -> Entity
  PriceBreakdownEntity toEntity(PriceBreakdown model);
}

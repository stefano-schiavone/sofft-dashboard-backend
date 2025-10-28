package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Price;
import com.dashboard.SOFFT.Dashboard.repository.entity.PriceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Price (model) and PriceEntity (JPA entity) */
@Mapper(componentModel = "spring")
public interface PriceMapper {

  PriceMapper INSTANCE = Mappers.getMapper(PriceMapper.class);

  // Entity -> Model
  Price toModel(PriceEntity entity);

  // Model -> Entity
  PriceEntity toEntity(Price model);
}

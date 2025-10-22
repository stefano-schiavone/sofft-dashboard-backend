package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between SalesPerson (model) and SalesPersonEntity (JPA entity) */
@Mapper(componentModel = "spring")
public interface SalesPersonMapper {

  SalesPersonMapper INSTANCE = Mappers.getMapper(SalesPersonMapper.class);

  // Entity -> Model
  SalesPerson toModel(SalesPersonEntity entity);

  // Model -> Entity
  SalesPersonEntity toEntity(SalesPerson model);
}

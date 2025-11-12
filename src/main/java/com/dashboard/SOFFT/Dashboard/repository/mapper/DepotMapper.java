package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Depot;
import com.dashboard.SOFFT.Dashboard.repository.entity.DepotEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Depot (model) and DepotEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {SalesOfferMapper.class} // nested mapping
    )
public interface DepotMapper {

  DepotMapper INSTANCE = Mappers.getMapper(DepotMapper.class);

  // Entity -> Model
  
  Depot toModel(DepotEntity entity);

  // Model -> Entity
  DepotEntity toEntity(Depot model);
}

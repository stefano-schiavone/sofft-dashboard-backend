package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Location;
import com.dashboard.SOFFT.Dashboard.repository.entity.LocationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Location (model) and LocationEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {AddressMapper.class} // for nested Address mapping
    )
public interface LocationMapper {

  LocationMapper INSTANCE = Mappers.getMapper(LocationMapper.class);

  // Entity -> Model
  Location toModel(LocationEntity entity);

  // Model -> Entity
  LocationEntity toEntity(Location model);
}

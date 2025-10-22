package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Port;
import com.dashboard.SOFFT.Dashboard.repository.entity.PortEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Port (model) and PortEntity (JPA entity) */
@Mapper(componentModel = "spring")
public interface PortMapper {

  PortMapper INSTANCE = Mappers.getMapper(PortMapper.class);

  // Entity -> Model
  Port toModel(PortEntity entity);

  // Model -> Entity
  PortEntity toEntity(Port model);
}

package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Shipping;
import com.dashboard.SOFFT.Dashboard.repository.entity.ShippingEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Shipping (model) and ShippingEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {PortMapper.class} // nested Port mapping
    )
public interface ShippingMapper {

  ShippingMapper INSTANCE = Mappers.getMapper(ShippingMapper.class);

  // Entity -> Model
  Shipping toModel(ShippingEntity entity);

  // Model -> Entity
  ShippingEntity toEntity(Shipping model);
}

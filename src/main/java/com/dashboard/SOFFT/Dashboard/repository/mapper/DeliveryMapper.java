package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Delivery;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Delivery (model) and DeliveryEntity (JPA entity) */
@Mapper(
    componentModel = "spring",
    uses = {AddressMapper.class, ShippingMapper.class} // nested mapping
    )
public interface DeliveryMapper {

  DeliveryMapper INSTANCE = Mappers.getMapper(DeliveryMapper.class);

  // Entity -> Model
  Delivery toModel(DeliveryEntity entity);

  // Model -> Entity
  DeliveryEntity toEntity(Delivery model);
}

package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferOrder;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = {SalesOfferMapper.class})
public interface SalesOfferOrderMapper {
  SalesOfferOrder toModel(SalesOfferOrderEntity entity);

  SalesOfferOrderEntity toEntity(SalesOfferOrder model);
}
package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferOrder;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(
    componentModel = "spring",
    uses = {SalesOfferMapper.class})
public interface SalesOfferOrderMapper {

  SalesOfferOrderMapper INSTANCE = Mappers.getMapper(SalesOfferOrderMapper.class);

  @Mapping(source = "entity.salesOffer", target = "salesOffer")
  @Mapping(source = "entity.createdAt", target = "createdAt")
  SalesOfferOrder toModel(SalesOfferOrderEntity entity);

  @Mapping(source = "model.salesOffer", target = "salesOffer")
  @Mapping(source = "model.createdAt", target = "createdAt")
  SalesOfferOrderEntity toEntity(SalesOfferOrder model);
}
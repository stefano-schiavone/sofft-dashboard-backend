package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.SalesOfferOrder;
import com.dashboard.SOFFT.Dashboard.repository.entity.*;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {SalesOfferMapper.class})
public interface SalesOfferOrderMapper {

  SalesOfferOrder toModel(SalesOfferOrderEntity entity);

  SalesOfferOrderEntity toEntity(SalesOfferOrder model);
}
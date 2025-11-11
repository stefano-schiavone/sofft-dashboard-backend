package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.CrossSellProduct;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", uses = {
    PriceMapper.class,
    SalesOfferLineMapper.class
})
public interface CrossSellProductMapper {

  CrossSellProductMapper INSTANCE = Mappers.getMapper(CrossSellProductMapper.class);

  CrossSellProduct toModel(CrossSellProductEntity entity);

  CrossSellProductEntity toEntity(CrossSellProduct model);
}
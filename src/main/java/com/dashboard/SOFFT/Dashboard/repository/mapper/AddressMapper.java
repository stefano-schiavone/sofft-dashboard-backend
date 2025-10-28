package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/** Maps between Address (model) and AddressEntity (JPA entity). */
@Mapper(
    componentModel = "spring",
    uses = {CustomerCompanyMapper.class})
public interface AddressMapper {

  AddressMapper INSTANCE = Mappers.getMapper(AddressMapper.class);

  AddressEntity toEntity(Address model);

  Address toModel(AddressEntity entity);

  List<Address> toModel(List<AddressEntity> entities);

  List<AddressEntity> toEntity(List<Address> models);
}

package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.Address;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;


import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/** Maps between Address (model) and AddressEntity (JPA entity). */
@Mapper(componentModel = "spring", uses = { CustomerCompanyMapper.class })
public interface AddressMapper {

   @Mapping(source = "uuid", target = "uuid")
   @Mapping(target = "customerCompany", ignore = true)
   Address toModel(AddressEntity entity);

   AddressEntity toEntity(Address model);

   List<Address> toModel(List<AddressEntity> entities);

   List<AddressEntity> toEntity(List<Address> models);
}

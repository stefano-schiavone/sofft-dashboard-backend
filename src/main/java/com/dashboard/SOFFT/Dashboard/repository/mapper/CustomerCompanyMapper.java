package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.CustomerCompany;
import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerCompanyMapper {
  CustomerCompanyEntity toEntity(CustomerCompany model);

  CustomerCompany toModel(CustomerCompanyEntity entity);
}

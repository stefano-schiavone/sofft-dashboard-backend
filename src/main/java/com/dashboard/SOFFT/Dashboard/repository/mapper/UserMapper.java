package com.dashboard.SOFFT.Dashboard.repository.mapper;

import com.dashboard.SOFFT.Dashboard.model.User;
import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {

  UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

  default User toModel(UserEntity entity) {
    if (entity == null) return null;
    return new User(entity.getFullName(), entity.getEmail(), entity.getPassword());
  }

  default UserEntity toEntity(User model) {
    if (model == null) return null;
    UserEntity entity = new UserEntity();
    entity.setFullName(model.getFullName());
    entity.setEmail(model.getEmail());
    entity.setPassword(model.getPassword());
    return entity;
  }
}

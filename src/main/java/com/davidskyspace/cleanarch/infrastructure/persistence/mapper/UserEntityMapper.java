package com.davidskyspace.cleanarch.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.infrastructure.persistence.entity.UserJpaEntity;

@Mapper(componentModel = "spring")
public interface UserEntityMapper {

    User toDomain(UserJpaEntity entity);

    UserJpaEntity toJpaEntity(User domain);
}

package ${package}.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import ${package}.domain.entity.User;
import ${package}.infrastructure.persistence.entity.UserJpaEntity;

@Mapper(componentModel = "spring")
public interface UserEntityMapper {

    User toDomain(UserJpaEntity entity);

    UserJpaEntity toJpaEntity(User domain);
}

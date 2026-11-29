package com.davidskyspace.cleanarch.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.infrastructure.persistence.entity.ProductJpaEntity;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {

    Product toDomain(ProductJpaEntity entity);

    ProductJpaEntity toJpaEntity(Product domain);
}

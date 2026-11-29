package ${package}.infrastructure.persistence.mapper;

import org.mapstruct.Mapper;

import ${package}.domain.entity.Product;
import ${package}.infrastructure.persistence.entity.ProductJpaEntity;

@Mapper(componentModel = "spring")
public interface ProductEntityMapper {

    Product toDomain(ProductJpaEntity entity);

    ProductJpaEntity toJpaEntity(Product domain);
}

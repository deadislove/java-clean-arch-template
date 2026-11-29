package com.davidskyspace.cleanarch.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.Product;
import com.davidskyspace.cleanarch.domain.repository.ProductRepository;
import com.davidskyspace.cleanarch.infrastructure.persistence.entity.ProductJpaEntity;
import com.davidskyspace.cleanarch.infrastructure.persistence.mapper.ProductEntityMapper;
import com.davidskyspace.cleanarch.infrastructure.persistence.repository.ProductJpaRepository;

import lombok.RequiredArgsConstructor;

/**
 * Implements the domain ProductRepository contract by delegating to the
 * Spring Data JPA technical repository and the entity mapper.
 */
@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;
    private final ProductEntityMapper mapper;

    @Override
    public Result<List<Product>> getProducts() {
        try {
            List<Product> products = jpaRepository.findAll().stream()
                    .map(mapper::toDomain)
                    .toList();
            return Result.ok(products);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<Product>> findProductById(Long id) {
        try {
            return Result.ok(jpaRepository.findById(id).map(mapper::toDomain));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Product> createProduct(Product data) {
        try {
            ProductJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(data));
            return Result.ok(mapper.toDomain(saved));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<Product>> updateProduct(Long id, Product data) {
        try {
            Optional<ProductJpaEntity> existing = jpaRepository.findById(id);
            if (existing.isEmpty()) {
                return Result.ok(Optional.empty());
            }

            ProductJpaEntity entity = existing.get();
            entity.setName(data.getName());
            entity.setDescription(data.getDescription());
            entity.setPrice(data.getPrice());

            ProductJpaEntity saved = jpaRepository.save(entity);
            return Result.ok(Optional.of(mapper.toDomain(saved)));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Boolean> deleteProduct(Long id) {
        try {
            if (!jpaRepository.existsById(id)) {
                return Result.ok(false);
            }
            jpaRepository.deleteById(id);
            return Result.ok(true);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }
}

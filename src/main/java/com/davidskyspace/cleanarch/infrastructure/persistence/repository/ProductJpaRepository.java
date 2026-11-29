package com.davidskyspace.cleanarch.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.davidskyspace.cleanarch.infrastructure.persistence.entity.ProductJpaEntity;

/**
 * Spring Data JPA technical interface, auto-generated, not the domain
 * ProductRepository contract. ProductRepositoryAdapter bridges the two.
 */
public interface ProductJpaRepository extends JpaRepository<ProductJpaEntity, Long> {
}

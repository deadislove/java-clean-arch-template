package com.davidskyspace.cleanarch.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.davidskyspace.cleanarch.infrastructure.persistence.entity.UserJpaEntity;

/**
 * Spring Data JPA technical interface, auto-generated, not the domain
 * UserRepository contract. UserRepositoryAdapter bridges the two.
 */
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {
}

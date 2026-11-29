package com.davidskyspace.cleanarch.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;
import com.davidskyspace.cleanarch.infrastructure.persistence.entity.UserJpaEntity;
import com.davidskyspace.cleanarch.infrastructure.persistence.mapper.UserEntityMapper;
import com.davidskyspace.cleanarch.infrastructure.persistence.repository.UserJpaRepository;

import lombok.RequiredArgsConstructor;

/**
 * Implements the domain UserRepository contract by delegating to the
 * Spring Data JPA technical repository and the entity mapper.
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    @Override
    public Result<List<User>> getUsers() {
        try {
            List<User> users = jpaRepository.findAll().stream()
                    .map(mapper::toDomain)
                    .toList();
            return Result.ok(users);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<User>> findUserById(Long id) {
        try {
            return Result.ok(jpaRepository.findById(id).map(mapper::toDomain));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<User> createUser(User data) {
        try {
            UserJpaEntity saved = jpaRepository.save(mapper.toJpaEntity(data));
            return Result.ok(mapper.toDomain(saved));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Optional<User>> updateUser(Long id, User data) {
        try {
            Optional<UserJpaEntity> existing = jpaRepository.findById(id);
            if (existing.isEmpty()) {
                return Result.ok(Optional.empty());
            }

            UserJpaEntity entity = existing.get();
            entity.setUsername(data.getUsername());
            entity.setEmail(data.getEmail());

            UserJpaEntity saved = jpaRepository.save(entity);
            return Result.ok(Optional.of(mapper.toDomain(saved)));
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @Override
    public Result<Boolean> deleteUser(Long id) {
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

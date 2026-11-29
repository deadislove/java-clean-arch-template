package com.davidskyspace.cleanarch.domain.repository;

import java.util.List;
import java.util.Optional;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;

/**
 * Defined in the domain layer; implemented by an adapter in infrastructure.
 */
public interface UserRepository {

    Result<List<User>> getUsers();

    Result<Optional<User>> findUserById(Long id);

    Result<User> createUser(User data);

    Result<Optional<User>> updateUser(Long id, User data);

    Result<Boolean> deleteUser(Long id);
}

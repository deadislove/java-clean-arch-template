package com.davidskyspace.cleanarch.application.usecase.user;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DeleteUserUseCase {

    private final UserRepository userRepository;

    public Result<Boolean> execute(Long id) {
        Result<Boolean> result = userRepository.deleteUser(id);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        if (!result.getValue()) {
            return Result.fail("User not found: " + id);
        }

        return Result.ok(true);
    }
}

package com.davidskyspace.cleanarch.application.usecase.user;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.application.dto.user.UpdateUserUseCaseInput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UpdateUserUseCase {

    private final UserRepository userRepository;

    public Result<GetUserUseCaseOutput> execute(Long id, UpdateUserUseCaseInput input) {
        User data = User.builder()
                .username(input.getUsername())
                .email(input.getEmail())
                .build();

        Result<Optional<User>> result = userRepository.updateUser(id, data);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        Optional<User> updated = result.getValue();
        if (updated.isEmpty()) {
            return Result.fail("User not found: " + id);
        }

        return Result.ok(GetUserUseCaseOutput.fromDomain(updated.get()));
    }
}

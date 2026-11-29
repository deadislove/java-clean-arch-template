package com.davidskyspace.cleanarch.application.usecase.user;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GetUserUseCase {

    private final UserRepository userRepository;

    public Result<GetUserUseCaseOutput> execute(Long id) {
        Result<Optional<User>> result = userRepository.findUserById(id);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        Optional<User> user = result.getValue();
        if (user.isEmpty()) {
            return Result.fail("User not found: " + id);
        }

        return Result.ok(GetUserUseCaseOutput.fromDomain(user.get()));
    }
}

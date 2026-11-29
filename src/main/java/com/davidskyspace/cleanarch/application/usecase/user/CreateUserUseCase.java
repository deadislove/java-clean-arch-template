package com.davidskyspace.cleanarch.application.usecase.user;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.user.CreateUserUseCaseInput;
import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CreateUserUseCase {

    private final UserRepository userRepository;

    public Result<GetUserUseCaseOutput> execute(CreateUserUseCaseInput input) {
        User user = User.builder()
                .username(input.getUsername())
                .email(input.getEmail())
                .build();

        Result<User> result = userRepository.createUser(user);
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        return Result.ok(GetUserUseCaseOutput.fromDomain(result.getValue()));
    }
}

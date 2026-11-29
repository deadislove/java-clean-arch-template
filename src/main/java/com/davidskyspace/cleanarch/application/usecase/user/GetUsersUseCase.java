package com.davidskyspace.cleanarch.application.usecase.user;

import java.util.List;

import org.springframework.stereotype.Component;

import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class GetUsersUseCase {

    private final UserRepository userRepository;

    public Result<List<GetUserUseCaseOutput>> execute() {
        Result<List<User>> result = userRepository.getUsers();
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }

        List<GetUserUseCaseOutput> output = result.getValue().stream()
                .map(GetUserUseCaseOutput::fromDomain)
                .toList();

        return Result.ok(output);
    }
}

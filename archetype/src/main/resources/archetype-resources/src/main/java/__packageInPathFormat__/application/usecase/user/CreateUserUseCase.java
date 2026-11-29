package ${package}.application.usecase.user;

import org.springframework.stereotype.Component;

import ${package}.application.dto.user.CreateUserUseCaseInput;
import ${package}.application.dto.user.GetUserUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.User;
import ${package}.domain.repository.UserRepository;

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

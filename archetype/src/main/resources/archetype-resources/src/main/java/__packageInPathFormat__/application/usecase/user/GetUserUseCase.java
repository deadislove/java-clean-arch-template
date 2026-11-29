package ${package}.application.usecase.user;

import java.util.Optional;

import org.springframework.stereotype.Component;

import ${package}.application.dto.user.GetUserUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.User;
import ${package}.domain.repository.UserRepository;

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

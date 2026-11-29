package ${package}.application.usecase.user;

import java.util.List;

import org.springframework.stereotype.Component;

import ${package}.application.dto.user.GetUserUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.User;
import ${package}.domain.repository.UserRepository;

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

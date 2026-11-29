package ${package}.application.usecase.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ${package}.application.dto.user.CreateUserUseCaseInput;
import ${package}.application.dto.user.GetUserUseCaseOutput;
import ${package}.domain.core.Result;
import ${package}.domain.entity.User;
import ${package}.domain.repository.UserRepository;

/**
 * Pure JUnit 5 + Mockito test: no Spring context, proving the use case is a
 * plain POJO that only depends on the domain UserRepository contract.
 */
@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void createsUserAndReturnsOutput() {
        CreateUserUseCase useCase = new CreateUserUseCase(userRepository);
        User saved = User.builder().id(1L).username("alice").email("alice@example.com").build();
        when(userRepository.createUser(any(User.class))).thenReturn(Result.ok(saved));

        CreateUserUseCaseInput input = CreateUserUseCaseInput.builder()
                .username("alice")
                .email("alice@example.com")
                .build();

        Result<GetUserUseCaseOutput> result = useCase.execute(input);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getId()).isEqualTo(1L);
        assertThat(result.getValue().getUsername()).isEqualTo("alice");
        verify(userRepository).createUser(any(User.class));
    }

    @Test
    void propagatesRepositoryFailure() {
        CreateUserUseCase useCase = new CreateUserUseCase(userRepository);
        when(userRepository.createUser(any(User.class))).thenReturn(Result.fail("email already in use"));

        CreateUserUseCaseInput input = CreateUserUseCaseInput.builder()
                .username("alice")
                .email("alice@example.com")
                .build();

        Result<GetUserUseCaseOutput> result = useCase.execute(input);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).containsExactly("email already in use");
    }
}

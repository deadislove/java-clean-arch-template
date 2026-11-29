package com.davidskyspace.cleanarch.application.usecase.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.domain.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class GetUserUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void returnsUserWhenFound() {
        GetUserUseCase useCase = new GetUserUseCase(userRepository);
        User user = User.builder().id(1L).username("alice").email("alice@example.com").build();
        when(userRepository.findUserById(1L)).thenReturn(Result.ok(Optional.of(user)));

        Result<GetUserUseCaseOutput> result = useCase.execute(1L);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getUsername()).isEqualTo("alice");
    }

    @Test
    void failsWhenUserMissing() {
        GetUserUseCase useCase = new GetUserUseCase(userRepository);
        when(userRepository.findUserById(99L)).thenReturn(Result.ok(Optional.empty()));

        Result<GetUserUseCaseOutput> result = useCase.execute(99L);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrors()).containsExactly("User not found: 99");
    }
}

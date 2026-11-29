package com.davidskyspace.cleanarch.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.domain.entity.User;
import com.davidskyspace.cleanarch.infrastructure.persistence.mapper.UserEntityMapper;
import com.davidskyspace.cleanarch.infrastructure.persistence.repository.UserJpaRepository;

/**
 * @DataJpaTest boots only the JPA slice against H2 in-memory, no web layer,
 * no full ApplicationContext. The mapper is resolved via MapStruct's factory
 * directly so this test doesn't depend on component scanning.
 */
@DataJpaTest
class UserRepositoryAdapterTest {

    @Autowired
    private UserJpaRepository userJpaRepository;

    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UserRepositoryAdapter(userJpaRepository, Mappers.getMapper(UserEntityMapper.class));
    }

    @Test
    void createsAndFindsUser() {
        User saved = adapter.createUser(User.builder().username("bob").email("bob@example.com").build()).getValue();

        Result<Optional<User>> found = adapter.findUserById(saved.getId());

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isPresent();
        assertThat(found.getValue().get().getUsername()).isEqualTo("bob");
    }

    @Test
    void returnsEmptyOptionalWhenUserMissing() {
        Result<Optional<User>> found = adapter.findUserById(999L);

        assertThat(found.isSuccess()).isTrue();
        assertThat(found.getValue()).isEmpty();
    }

    @Test
    void deletesUser() {
        User saved = adapter.createUser(User.builder().username("carol").email("carol@example.com").build()).getValue();

        Result<Boolean> deleted = adapter.deleteUser(saved.getId());

        assertThat(deleted.getValue()).isTrue();
        assertThat(adapter.findUserById(saved.getId()).getValue()).isEmpty();
    }
}

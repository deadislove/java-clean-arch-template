package com.davidskyspace.cleanarch.interfaces.http.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.davidskyspace.cleanarch.interfaces.http.dto.user.CreateUserRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.UserResponseDto;
import com.davidskyspace.cleanarch.shared.response.ApiResponse;

/**
 * Full Spring context + real HTTP round trip over a random port, the
 * template's e2e layer (equivalent to the NestJS version's test/ e2e suite).
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class UserControllerE2ETest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createsAndFetchesUser() {
        CreateUserRequestDto request = new CreateUserRequestDto();
        request.setUsername("dave");
        request.setEmail("dave@example.com");

        ResponseEntity<ApiResponse<UserResponseDto>> createResponse = restTemplate.exchange(
                "/api/users",
                org.springframework.http.HttpMethod.POST,
                new org.springframework.http.HttpEntity<>(request),
                new ParameterizedTypeReference<ApiResponse<UserResponseDto>>() {});

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Long id = createResponse.getBody().getData().getId();

        ResponseEntity<ApiResponse<UserResponseDto>> getResponse = restTemplate.exchange(
                "/api/users/" + id,
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<UserResponseDto>>() {});

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody().getData().getUsername()).isEqualTo("dave");
    }

    @Test
    void returnsNotFoundForMissingUser() {
        ResponseEntity<ApiResponse<UserResponseDto>> response = restTemplate.exchange(
                "/api/users/999999",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<UserResponseDto>>() {});

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}

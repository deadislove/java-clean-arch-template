package com.davidskyspace.cleanarch.interfaces.http.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.application.usecase.user.CreateUserUseCase;
import com.davidskyspace.cleanarch.application.usecase.user.DeleteUserUseCase;
import com.davidskyspace.cleanarch.application.usecase.user.GetUserUseCase;
import com.davidskyspace.cleanarch.application.usecase.user.GetUsersUseCase;
import com.davidskyspace.cleanarch.application.usecase.user.UpdateUserUseCase;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.CreateUserRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.UpdateUserRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.UserResponseDto;
import com.davidskyspace.cleanarch.interfaces.http.mapper.UserRequestMapper;
import com.davidskyspace.cleanarch.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final GetUsersUseCase getUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final UserRequestMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponseDto>> create(@Valid @RequestBody CreateUserRequestDto dto) {
        Result<GetUserUseCaseOutput> result = createUserUseCase.execute(mapper.toUseCaseInput(dto));
        return ApiResponse.from(mapToResponse(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> getById(@PathVariable Long id) {
        Result<GetUserUseCaseOutput> result = getUserUseCase.execute(id);
        return ApiResponse.from(mapToResponse(result), HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getAll() {
        Result<List<GetUserUseCaseOutput>> result = getUsersUseCase.execute();
        if (result.isFailure()) {
            return ApiResponse.from(Result.fail(result.getErrors()));
        }
        List<UserResponseDto> body = result.getValue().stream().map(mapper::toResponseDto).toList();
        return ApiResponse.from(Result.ok(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponseDto>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRequestDto dto) {
        Result<GetUserUseCaseOutput> result = updateUserUseCase.execute(id, mapper.toUseCaseInput(dto));
        return ApiResponse.from(mapToResponse(result), HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> delete(@PathVariable Long id) {
        Result<Boolean> result = deleteUserUseCase.execute(id);
        return ApiResponse.from(result, HttpStatus.NOT_FOUND);
    }

    private Result<UserResponseDto> mapToResponse(Result<GetUserUseCaseOutput> result) {
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }
        return Result.ok(mapper.toResponseDto(result.getValue()));
    }
}

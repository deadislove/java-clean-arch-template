package com.davidskyspace.cleanarch.interfaces.http.mapper;

import org.mapstruct.Mapper;

import com.davidskyspace.cleanarch.application.dto.user.CreateUserUseCaseInput;
import com.davidskyspace.cleanarch.application.dto.user.GetUserUseCaseOutput;
import com.davidskyspace.cleanarch.application.dto.user.UpdateUserUseCaseInput;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.CreateUserRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.UpdateUserRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.user.UserResponseDto;

/**
 * Converts between Controller DTOs and UseCase Input/Output so neither the
 * controller nor the use case depends on the other's DTO type directly.
 */
@Mapper(componentModel = "spring")
public interface UserRequestMapper {

    CreateUserUseCaseInput toUseCaseInput(CreateUserRequestDto dto);

    UpdateUserUseCaseInput toUseCaseInput(UpdateUserRequestDto dto);

    UserResponseDto toResponseDto(GetUserUseCaseOutput output);
}

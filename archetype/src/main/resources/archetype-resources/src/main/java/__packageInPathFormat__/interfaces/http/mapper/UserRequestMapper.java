package ${package}.interfaces.http.mapper;

import org.mapstruct.Mapper;

import ${package}.application.dto.user.CreateUserUseCaseInput;
import ${package}.application.dto.user.GetUserUseCaseOutput;
import ${package}.application.dto.user.UpdateUserUseCaseInput;
import ${package}.interfaces.http.dto.user.CreateUserRequestDto;
import ${package}.interfaces.http.dto.user.UpdateUserRequestDto;
import ${package}.interfaces.http.dto.user.UserResponseDto;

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

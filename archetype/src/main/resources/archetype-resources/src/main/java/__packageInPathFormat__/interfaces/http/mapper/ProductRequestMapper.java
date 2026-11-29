package ${package}.interfaces.http.mapper;

import org.mapstruct.Mapper;

import ${package}.application.dto.product.CreateProductUseCaseInput;
import ${package}.application.dto.product.GetProductUseCaseOutput;
import ${package}.application.dto.product.UpdateProductUseCaseInput;
import ${package}.interfaces.http.dto.product.CreateProductRequestDto;
import ${package}.interfaces.http.dto.product.ProductResponseDto;
import ${package}.interfaces.http.dto.product.UpdateProductRequestDto;

/**
 * Converts between Controller DTOs and UseCase Input/Output so neither the
 * controller nor the use case depends on the other's DTO type directly.
 */
@Mapper(componentModel = "spring")
public interface ProductRequestMapper {

    CreateProductUseCaseInput toUseCaseInput(CreateProductRequestDto dto);

    UpdateProductUseCaseInput toUseCaseInput(UpdateProductRequestDto dto);

    ProductResponseDto toResponseDto(GetProductUseCaseOutput output);
}

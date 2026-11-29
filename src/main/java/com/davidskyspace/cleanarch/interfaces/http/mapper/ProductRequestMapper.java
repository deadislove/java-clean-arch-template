package com.davidskyspace.cleanarch.interfaces.http.mapper;

import org.mapstruct.Mapper;

import com.davidskyspace.cleanarch.application.dto.product.CreateProductUseCaseInput;
import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.application.dto.product.UpdateProductUseCaseInput;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.CreateProductRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.ProductResponseDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.UpdateProductRequestDto;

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

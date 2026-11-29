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

import com.davidskyspace.cleanarch.application.dto.product.GetProductUseCaseOutput;
import com.davidskyspace.cleanarch.application.usecase.product.CreateProductUseCase;
import com.davidskyspace.cleanarch.application.usecase.product.DeleteProductUseCase;
import com.davidskyspace.cleanarch.application.usecase.product.GetProductUseCase;
import com.davidskyspace.cleanarch.application.usecase.product.GetProductsUseCase;
import com.davidskyspace.cleanarch.application.usecase.product.UpdateProductUseCase;
import com.davidskyspace.cleanarch.domain.core.Result;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.CreateProductRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.ProductResponseDto;
import com.davidskyspace.cleanarch.interfaces.http.dto.product.UpdateProductRequestDto;
import com.davidskyspace.cleanarch.interfaces.http.mapper.ProductRequestMapper;
import com.davidskyspace.cleanarch.shared.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductUseCase getProductUseCase;
    private final GetProductsUseCase getProductsUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final ProductRequestMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDto>> create(@Valid @RequestBody CreateProductRequestDto dto) {
        Result<GetProductUseCaseOutput> result = createProductUseCase.execute(mapper.toUseCaseInput(dto));
        return ApiResponse.from(mapToResponse(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> getById(@PathVariable Long id) {
        Result<GetProductUseCaseOutput> result = getProductUseCase.execute(id);
        return ApiResponse.from(mapToResponse(result), HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponseDto>>> getAll() {
        Result<List<GetProductUseCaseOutput>> result = getProductsUseCase.execute();
        if (result.isFailure()) {
            return ApiResponse.from(Result.fail(result.getErrors()));
        }
        List<ProductResponseDto> body = result.getValue().stream().map(mapper::toResponseDto).toList();
        return ApiResponse.from(Result.ok(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDto>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateProductRequestDto dto) {
        Result<GetProductUseCaseOutput> result = updateProductUseCase.execute(id, mapper.toUseCaseInput(dto));
        return ApiResponse.from(mapToResponse(result), HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> delete(@PathVariable Long id) {
        Result<Boolean> result = deleteProductUseCase.execute(id);
        return ApiResponse.from(result, HttpStatus.NOT_FOUND);
    }

    private Result<ProductResponseDto> mapToResponse(Result<GetProductUseCaseOutput> result) {
        if (result.isFailure()) {
            return Result.fail(result.getErrors());
        }
        return Result.ok(mapper.toResponseDto(result.getValue()));
    }
}
